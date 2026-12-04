package ru.roughcipher.spike.server.motd;

import net.minecraft.server.MinecraftServer;
import ru.roughcipher.spike.config.SpikeConfig;

import java.util.List;

public final class DynamicMotd {

	private DynamicMotd() {
	}

	public static String resolve(MinecraftServer server) {
		if (!SpikeConfig.motdDynamic) {
			return server.motd;
		}
		List<String> lines = SpikeConfig.motdLines;
		if (lines.isEmpty()) {
			return server.motd;
		}
		long intervalMs = Math.max(1, SpikeConfig.motdIntervalSeconds) * 1000L;
		int index = (int) ((System.currentTimeMillis() / intervalMs) % lines.size());
		return lines.get(index);
	}
}
