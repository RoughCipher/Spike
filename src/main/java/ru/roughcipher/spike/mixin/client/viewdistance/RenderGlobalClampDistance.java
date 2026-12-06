package ru.roughcipher.spike.mixin.client.viewdistance;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.RenderGlobal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.roughcipher.spike.client.ServerViewDistance;

@Mixin(RenderGlobal.class)
public abstract class RenderGlobalClampDistance {

	@Shadow
	private int renderDistance;

	@Inject(method = "allChanged()V", at = @At("TAIL"))
	private void spike$clampRenderDistance(CallbackInfo ci) {
		this.renderDistance = ServerViewDistance.effective(GameSettings.RENDER_DISTANCE.value);
	}

	@WrapWithCondition(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/RenderGlobal;allChanged()V"
		)
	)
	private boolean spike$onlyRebuildIfEffectiveChanged(RenderGlobal self) {
		int effective = ServerViewDistance.effective(GameSettings.RENDER_DISTANCE.value);
		return effective != this.renderDistance;
	}
}
