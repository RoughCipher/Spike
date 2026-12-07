package ru.roughcipher.spike.mixin.core.furnace;

import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntityFurnaceBlast;
import net.minecraft.core.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TileEntityFurnaceBlast.class)
public abstract class TileEntityFurnaceBlastEternalNetherrack {

	@Redirect(
		method = "tick",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/core/item/ItemStack;itemID:I",
			opcode = Opcodes.GETFIELD,
			ordinal = 0
		)
	)
	private int spike$netherrackAsEternalFuel(ItemStack stack) {
		int id = stack.itemID;
		return id == Blocks.NETHERRACK.id() ? Blocks.COBBLE_NETHERRACK.id() : id;
	}
}
