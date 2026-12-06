package ru.roughcipher.spike.mixin.server.seed;

import net.minecraft.server.net.handler.PacketHandlerLogin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import ru.roughcipher.spike.config.SpikeConfig;

@Mixin(PacketHandlerLogin.class)
public abstract class PacketHandlerLoginHideSeed {

	@ModifyArg(
		method = "doLogin",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/core/net/packet/PacketLogin;<init>(Ljava/lang/String;Ljava/util/UUID;IJIIILjava/lang/String;)V"
		),
		index = 3
	)
	private long spike$hideSeed(long originalSeed) {
		return SpikeConfig.hideSeed ? 0L : originalSeed;
	}
}
