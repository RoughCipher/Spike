package ru.roughcipher.spike.mixin.client.net;

import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.core.net.packet.PacketDisconnect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.roughcipher.spike.client.ServerViewDistance;

@Mixin(PacketHandlerClient.class)
public abstract class PacketHandlerClientClearViewDistance {

	@Inject(method = "handleDisconnect", at = @At("HEAD"))
	private void spike$clearViewDistanceOnDisconnect(PacketDisconnect packetDisconnect, CallbackInfo ci) {
		ServerViewDistance.clear();
	}

	@Inject(method = "handleErrorMessage", at = @At("HEAD"))
	private void spike$clearViewDistanceOnError(String message, Object[] objects, CallbackInfo ci) {
		ServerViewDistance.clear();
	}
}
