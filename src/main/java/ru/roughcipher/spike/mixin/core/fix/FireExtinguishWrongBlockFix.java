package ru.roughcipher.spike.mixin.core.fix;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

//TODO: Удалить при обновлении.
@Mixin(World.class)
public abstract class FireExtinguishWrongBlockFix {

	@ModifyArg(
		method = "onBlockHit(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/util/helper/Side;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/core/world/World;setBlockTypeNotify(Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/block/Block;)Z"
		)
	)
	private TilePosc spike$extinguishAtOffset(TilePosc original, @Local(name = "offsetPos") TilePos offsetPos) {
		return offsetPos;
	}
}
