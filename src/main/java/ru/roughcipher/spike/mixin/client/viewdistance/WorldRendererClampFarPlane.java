package ru.roughcipher.spike.mixin.client.viewdistance;

import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.WorldRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.roughcipher.spike.client.ServerViewDistance;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererClampFarPlane {

	@Inject(
		method = "getProjectionMatrix",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/client/render/WorldRenderer;farPlaneDistance:F",
			opcode = org.objectweb.asm.Opcodes.PUTFIELD,
			shift = At.Shift.AFTER,
			ordinal = 0
		)
	)
	private void spike$clampFarPlaneProjection(Matrix4f matrix, float partialTick, CallbackInfoReturnable<Matrix4f> cir) {
		WorldRenderer self = (WorldRenderer) (Object) this;
		int effective = ServerViewDistance.effective(GameSettings.RENDER_DISTANCE.value);
		self.farPlaneDistance = effective * 16.0F;
	}

	@Inject(
		method = "renderHand",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/client/render/WorldRenderer;farPlaneDistance:F",
			opcode = org.objectweb.asm.Opcodes.PUTFIELD,
			shift = At.Shift.AFTER,
			ordinal = 0
		)
	)
	private void spike$clampFarPlaneHand(float partialTick, CallbackInfo ci) {
		WorldRenderer self = (WorldRenderer) (Object) this;
		int effective = ServerViewDistance.effective(GameSettings.RENDER_DISTANCE.value);
		self.farPlaneDistance = effective * 16.0F;
	}
}
