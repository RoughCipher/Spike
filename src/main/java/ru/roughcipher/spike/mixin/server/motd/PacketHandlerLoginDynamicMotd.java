package ru.roughcipher.spike.mixin.server.motd;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.net.handler.PacketHandlerLogin;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.roughcipher.spike.server.motd.DynamicMotd;

@Mixin(PacketHandlerLogin.class)
public abstract class PacketHandlerLoginDynamicMotd {

	@Redirect(
		method = "handlePingHandshake",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/server/MinecraftServer;motd:Ljava/lang/String;",
			opcode = Opcodes.GETFIELD
		)
	)
	private String spike$dynamicMotd(MinecraftServer server) {
		return DynamicMotd.resolve(server);
	}
}
