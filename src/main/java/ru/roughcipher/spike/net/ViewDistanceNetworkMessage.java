package ru.roughcipher.spike.net;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.NotNull;
import ru.roughcipher.spike.client.ServerViewDistance;
import turniplabs.halplibe.helper.network.NetworkMessage;
import turniplabs.halplibe.helper.network.UniversalPacket;

public class ViewDistanceNetworkMessage implements NetworkMessage {

	public int viewDistance;

	public ViewDistanceNetworkMessage() {
	}

	public ViewDistanceNetworkMessage(int viewDistance) {
		this.viewDistance = viewDistance;
	}

	@Override
	public void encodeToUniversalPacket(@NotNull UniversalPacket packet) {
		packet.writeByte((byte) Math.max(2, Math.min(32, this.viewDistance)));
	}

	@Override
	public void decodeFromUniversalPacket(@NotNull UniversalPacket packet) {
		this.viewDistance = Byte.toUnsignedInt(packet.readByte());
	}

	@Override
	@Environment(EnvType.CLIENT)
	public void handleClientEnv(NetworkContext context) {
		int previous = ServerViewDistance.get();
		ServerViewDistance.set(this.viewDistance);
		if (previous != ServerViewDistance.get()) {
			Minecraft mc = Minecraft.getMinecraft();
			if (mc.renderGlobal != null) {
				mc.renderGlobal.allChanged();
			}
		}
	}
}
