package ru.roughcipher.spike.mixin.server.viewdistance;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.PlayerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.roughcipher.spike.net.ViewDistanceNetworkMessage;
import turniplabs.halplibe.helper.network.NetworkHandler;

@Mixin(PlayerList.class)
public abstract class PlayerListSendViewDistance {

	@Shadow
	@Final
	private MinecraftServer server;

	@Inject(method = "playerLoggedIn", at = @At("TAIL"))
	private void spike$sendViewDistance(PlayerServer player, CallbackInfo ci) {
		NetworkHandler.sendToPlayer(player, new ViewDistanceNetworkMessage(this.server.viewDistance));
	}
}
