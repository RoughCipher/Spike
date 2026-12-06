package ru.roughcipher.spike.client;

public final class ServerViewDistance {

	private static int serverChunks = -1;

	private ServerViewDistance() {
	}

	public static void set(int chunks) {
		serverChunks = Math.max(2, Math.min(32, chunks));
	}

	public static void clear() {
		serverChunks = -1;
	}

	public static int get() {
		return serverChunks;
	}

	public static int effective(int clientChunks) {
		if (serverChunks <= 0) {
			return clientChunks;
		}
		return Math.min(clientChunks, serverChunks);
	}
}
