package ru.roughcipher.spike.config;

import ru.roughcipher.spike.Spike;
import turniplabs.halplibe.util.TomlConfigHandler;
import turniplabs.halplibe.util.toml.CommentedEntry;
import turniplabs.halplibe.util.toml.Entry;
import turniplabs.halplibe.util.toml.Toml;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SpikeConfig {

	public static boolean spawnChunks = false;
	public static int simulationDistance = 8;
	public static boolean hideSeed = false;
	public static boolean motdDynamic = false;
	public static int motdIntervalSeconds = 5;
	public static List<String> motdLines = List.of();

	private SpikeConfig() {
	}

	public static void load() {
		TomlConfigHandler config = createConfig();
		spawnChunks = config.getBoolean("spawn-chunks");
		simulationDistance = Math.max(2, Math.min(16, config.getInt("simulation-distance")));
		hideSeed = config.getBoolean("hide-seed");
		motdDynamic = config.getBoolean("motd-dynamic");
		motdIntervalSeconds = Math.max(1, config.getInt("motd-interval-seconds"));
		motdLines = readMotdLines(config);
	}

	private static TomlConfigHandler createConfig() {
		Toml defaults = buildDefaults();
		TomlConfigHandler config = new TomlConfigHandler(Spike.MOD_ID, defaults);
		Toml raw = config.getRawParsed();
		if (raw != null) {
			syncToDefaults(raw, defaults);
			config.writeConfig();
		}
		return config;
	}

	private static void syncToDefaults(Toml raw, Toml defaults) {
		Map<String, Object> preserved = new LinkedHashMap<>();
		for (String key : List.copyOf(raw.getOrderedKeys())) {
			if (key.startsWith(".")) {
				continue;
			}
			if (defaults.contains(key)) {
				preserved.put(key, raw.getEntry(key).getT());
			}
			raw.remove(key);
		}

		for (String key : defaults.getOrderedKeys()) {
			if (key.startsWith(".")) {
				continue;
			}
			Entry<?> defEntry = defaults.getEntry(key);
			Object value = preserved.containsKey(key) ? preserved.get(key) : defEntry.getT();
			if (defEntry instanceof CommentedEntry<?> commented) {
				raw.addEntry(key, commented.getComment(), value);
			} else {
				raw.addEntry(key, value);
			}
		}
	}

	private static Toml buildDefaults() {
		Toml defaults = new Toml("Spike configuration file.");
		defaults.addEntry(
			"spawn-chunks",
			"""
			Server only.
			Prepare and keep overworld spawn area loaded.""",
			false
		);
		defaults.addEntry(
			"simulation-distance",
			"""
			Client&Server.
			Chunk radius around each player for random ticks, weather, cave sounds
			and mob spawn. Default 8. Range 2-16.""",
			8
		);
		defaults.addEntry(
			"hide-seed",
			"""
			Server only.
			When true, world seed is not sent to players.
			/seed command still works for admins.""",
			false
		);
		defaults.addEntry(
			"motd-dynamic",
			"""
			Server only.
			When true, server list MOTD uses motd-list instead of server.properties motd.
			Rotate every motd-interval-seconds.""",
			false
		);
		defaults.addEntry(
			"motd-interval-seconds",
			"""
			Server only.
			Seconds between MOTD switches.""",
			5
		);
		defaults.addEntry(
			"motd-list",
			"""
			Server only.
			MOTDs separated by |.
			Example: A Better than Adventure! Server|Another message""",
			"A Better than Adventure! Server"
		);
		return defaults;
	}

	private static List<String> readMotdLines(TomlConfigHandler config) {
		String raw;
		try {
			raw = config.getString("motd-list");
		} catch (Throwable t) {
			return List.of();
		}
		if (raw == null || raw.isEmpty()) {
			return List.of();
		}
		List<String> lines = new ArrayList<>();
		for (String part : raw.split("\\|", -1)) {
			String line = part.trim();
			if (!line.isEmpty()) {
				lines.add(line);
			}
		}
		return List.copyOf(lines);
	}
}
