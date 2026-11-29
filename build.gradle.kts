plugins {
	alias(libs.plugins.loom)
	java
	id("io.github.nerdthened.jartighten") version "1.2.12"
}

val lwjglNatives = resolveLwjglNatives()

val modVersion = "${providers.gradleProperty("mod_version").get()}+${libs.versions.bta.get()}"
val modGroup: Provider<String> = providers.gradleProperty("mod_group")
val modName: Provider<String> = providers.gradleProperty("mod_name")

val javaVersion: Provider<Int> = libs.versions.java.map { it.toInt() }

base.archivesName = modName
group = modGroup.get()
version = modVersion
loom {
	val btaChannel = libs.versions.btaChannel.get()
	val btaVersion = (if (btaChannel == "nightly") "" else "v") + libs.versions.bta.get()
    customMinecraftMetadata.set("https://downloads.betterthanadventure.net/bta-client/${btaChannel}/$btaVersion/manifest.json")
}
repositories {
	mavenCentral()
	maven("https://maven.fabricmc.net/") {
		name = "Fabric"
	}
	ivy("https://github.com/Turnip-Labs/fabric-loader/releases/download/") {
		name = "FabricLoader"
		patternLayout {
			artifact("[revision]/[module]-[revision](-[classifier])(.[ext])")
		}
		metadataSources { artifact() }
	}
	val halplibeTag = "v${libs.versions.halplibe.get().substringBefore('+')}"
	ivy("https://github.com/Turnip-Labs/bta-halplibe/releases/download/") {
		name = "Halplibe"
		patternLayout {
			artifact("$halplibeTag/[module]-[revision](-[classifier])(.[ext])")
		}
		metadataSources { artifact() }
	}
	ivy("https://github.com/Better-than-Adventure") {
		name = "LegacyLwjgl"
		patternLayout {
			artifact("[organisation]/releases/download/[revision]/[module]-bta-[revision](-[classifier])(.[ext])")
		}
		metadataSources { artifact() }
	}
	ivy("https://piston-data.mojang.com") {
		patternLayout {
			artifact("v1/[organisation]/[revision]/[module].jar")
		}
		metadataSources { artifact() }
	}
}
@Suppress("GradleDuplicateDependency")
dependencies {
    minecraft("::${libs.versions.bta.get()}")

	// Required at compilation & runtime
	implementation(libs.loader)
	implementation(libs.halplibe)

	// MixinExtras
	val mixinExtras = libs.mixinExtras
	implementation(mixinExtras)
	annotationProcessor(mixinExtras)
	include(mixinExtras)

	// Only required at compilation
	compileOnly(libs.bundles.btaLwjgl)
	compileOnly(libs.joml)
	compileOnly(libs.joml.primitives)
	compileOnly(libs.slf4jApi)

	// Only required for development/launch at runtime
	runtimeClasspath(libs.clientJar)
	val lwjglVer = libs.versions.lwjgl.get()
	localRuntime(platform("org.lwjgl:lwjgl-bom:${lwjglVer}"))
	localRuntime("org.lwjgl:lwjgl::$lwjglNatives")
	localRuntime("org.lwjgl:lwjgl-glfw::$lwjglNatives")
	localRuntime("org.lwjgl:lwjgl-openal::$lwjglNatives")
	localRuntime("org.lwjgl:lwjgl-opengl::$lwjglNatives")
	localRuntime("org.lwjgl:lwjgl-stb::$lwjglNatives")
}
java {
	toolchain {
		languageVersion = javaVersion.map { JavaLanguageVersion.of(it) }
	}
	sourceCompatibility = JavaVersion.toVersion(javaVersion.get())
	targetCompatibility = JavaVersion.toVersion(javaVersion.get())
	withSourcesJar()
}
val licenseFile = run {
	val rootLicense = layout.projectDirectory.file("LICENSE")
	val parentLicense = layout.projectDirectory.file("../LICENSE")
	when {
		rootLicense.asFile.exists() -> {
			logger.lifecycle("Using LICENSE from project root: {}", rootLicense.asFile)
			rootLicense
		}
		parentLicense.asFile.exists() -> {
			logger.lifecycle("Using LICENSE from parent directory: {}", parentLicense.asFile)
			parentLicense
		}
		else -> {
			logger.warn("No LICENSE file found in project or parent directory.")
			null
		}
	}
}
tasks {
	withType<JavaCompile>().configureEach {
		options.encoding = "UTF-8"
		sourceCompatibility = javaVersion.get().toString()
		targetCompatibility = javaVersion.get().toString()
		if (javaVersion.get() > 8) options.release = javaVersion
	}
	named<UpdateDaemonJvm>("updateDaemonJvm") {
		languageVersion = libs.versions.gradleJava.map { JavaLanguageVersion.of(it.toInt()) }
	}
	withType<JavaExec>().configureEach { defaultCharacterEncoding = "UTF-8" }
	withType<Javadoc>().configureEach { options.encoding = "UTF-8" }
	withType<Test>().configureEach { defaultCharacterEncoding = "UTF-8" }
	withType<Jar>().configureEach {
		licenseFile?.let {
			from(it) {
				rename { original -> "${original}_${archiveBaseName.get()}" }
			}
		}
	}
	processResources {
		val resourceMap = mapOf(
			"version" to modVersion,
			"fabricloader" to libs.versions.loader.get(),
			"halplibe" to libs.versions.halplibe.get(),
			"java" to libs.versions.java.get()
		)
		inputs.properties(resourceMap)

		duplicatesStrategy = DuplicatesStrategy.INCLUDE
		with(copySpec {
			from("src/main/resources/") {
				include("fabric.mod.json")
				include("*.mixins.json")
				expand(resourceMap)
			}
		})
	}
}
// Removes all outdated manifest.json dependencies
configurations.configureEach {
	exclude(group = "org.lwjgl.lwjgl")
	exclude(group = "net.java.jutils")
	exclude(group = "net.java.jinput")
	exclude(group = "net.sf.jopt-simple")
	exclude(group = "net.minecraft", module = "launchwrapper")
}

fun resolveLwjglNatives(): String {
	return Pair(
		System.getProperty("os.name")!!,
		System.getProperty("os.arch")!!
	).let { (name, arch) ->
		when {
			arrayOf("Linux", "SunOS", "Unit").any { name.startsWith(it) } ->
				if (arrayOf("arm", "aarch64").any { arch.startsWith(it) })
					"natives-linux${if (arch.contains("64") || arch.startsWith("armv8")) "-arm64" else "-arm32"}"
				else
					"natives-linux"
			arrayOf("Mac OS X", "Darwin").any { name.startsWith(it) } ->
				"natives-macos${if (arch.startsWith("aarch64")) "-arm64" else ""}"
			arrayOf("Windows").any { name.startsWith(it) } ->
				if (arch.contains("64"))
					"natives-windows${if (arch.startsWith("aarch64")) "-arm64" else ""}"
				else
					"natives-windows-x86"
			else ->
				throw Error("Unrecognized or unsupported platform. Please set \"lwjglNatives\" manually")
		}
	}
}

//	gradlew jartighten
val jarTask = tasks.named<Jar>("jar")

tasks.named<io.github.NeRdTheNed.JarTighten.JarTightenTask>("jartighten") {
	group = "build"
	description = "Max JAR compression"
	dependsOn(jarTask)
	mustRunAfter(jarTask)

	inputFile.set(jarTask.flatMap { it.archiveFile })
	outputFile.set(
		layout.buildDirectory.file(
			jarTask.flatMap { jar ->
				jar.archiveFileName.map { name ->
					val base = name.removeSuffix(".jar")
					"libs/${base}-tightened.jar"
				}
			}
		)
	)

	removeTimestamps.set(true)
	removeComments.set(true)
	removeExtra.set(true)
	removeDirectoryEntries.set(false) // break BTA Lang.
	deduplicateEntries.set(true)
	sortEntries.set(true)
	recursiveStore.set(true)

	recompressZopfli.set(true)
	recompressZopfliPasses.set(1000)
	recompressJZopfli.set(true)
	recompressJZlib.set(true)
	recompressStandard.set(true)
	recompressStore.set(true)
	recompressMultithread.set(true)
	mode.set("EXTENSIVE")

	optimiseDeflateStreamExisting.set(true)
	optimiseDeflateStreamRecompress.set(true)
	compareDeflateStreamBits.set(true)
	mergeBlocks.set(true)
	// break Fabric loader, unzip, nested jars.
	// removeFileNames.set(true)
	// removeFileLength.set(true)
	// removeDirEntryLength.set(true)
	// zeroLocalFileHeaders.set(true)
	// removeEOCDInfo.set(true)
}
