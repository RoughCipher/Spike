package ru.roughcipher.spike.mixin.client.gui;

import net.minecraft.client.gui.server.ServerEntry;
import net.minecraft.client.gui.server.ServerManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.roughcipher.spike.client.server.CommunityServers;

@Mixin(ServerManager.class)
public abstract class ServerManagerNoCommunityHistory {

	@Inject(method = "onJoined", at = @At("HEAD"), cancellable = true)
	private void spike$skipCommunityHistory(ServerEntry entry, CallbackInfo ci) {
		if (CommunityServers.isCommunity(entry)) {
			ci.cancel();
		}
	}
}
