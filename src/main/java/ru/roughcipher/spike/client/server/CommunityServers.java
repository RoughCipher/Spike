package ru.roughcipher.spike.client.server;

import net.minecraft.client.gui.server.ServerEntry;
import net.minecraft.client.gui.server.ServerManager;
import org.jetbrains.annotations.NotNull;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class CommunityServers {

	private static final String[] ADDRESSES = {
		"pl1.nuvira.su:24018", // Elektroizolyator
		"stevecraft.mcserver.us", // SteveCraft
		"btanarchy.com", // Better Than Anarchy
	};

	private CommunityServers() {
	}

	@NotNull
	public static List<ServerEntry> getEntries(@NotNull ServerManager manager) {
		List<ServerEntry> list = new ArrayList<>(ADDRESSES.length);
		for (String address : ADDRESSES) {
			list.add(getOrCreate(manager, address));
		}
		return list;
	}

	public static boolean isCommunity(@NotNull ServerEntry entry) {
		for (String address : ADDRESSES) {
			if (uuidFor(address).equals(entry.uuid)) {
				return true;
			}
		}
		return false;
	}

	@NotNull
	private static UUID uuidFor(@NotNull String address) {
		return UUID.nameUUIDFromBytes(("spike-community:" + address).getBytes(StandardCharsets.UTF_8));
	}

	@NotNull
	private static ServerEntry getOrCreate(@NotNull ServerManager manager, @NotNull String address) {
		UUID uuid = uuidFor(address);

		manager.idToEntryLock.lock();
		try {
			ServerEntry existing = manager.idToEntryMap.get(uuid);
			if (existing != null) {
				return existing;
			}

			ServerEntry e = new ServerEntry(uuid, address);
			e.showIp = true;
			e.dirty = true;
			e.requestIcon = true;
			manager.idToEntryMap.put(uuid, e);
			return e;
		} finally {
			manager.idToEntryLock.unlock();
		}
	}
}
