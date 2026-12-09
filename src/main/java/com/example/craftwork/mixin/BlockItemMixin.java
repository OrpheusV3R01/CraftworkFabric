package com.example.craftwork.mixin;

import com.example.craftwork.block.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Запрещает ставить блоки в клетки слева и справа от разборочного стола.
 *
 * Столешница стола шире блока на 4 px, поэтому соседний блок пересекается с ней
 * геометрией и даёт Z-fighting. {@code DismantlingTableBlock#canPlaceAt} защищает
 * только установку самого стола; установку чужих блоков рядом с ним можно
 * перехватить только здесь, на входе в {@code BlockItem#place}.
 */
@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
	@Inject(
			method = "place(Lnet/minecraft/item/ItemPlacementContext;)Lnet/minecraft/util/ActionResult;",
			at = @At("HEAD"),
			cancellable = true)
	private void craftwork$forbidBesideDismantlingTable(ItemPlacementContext context,
			CallbackInfoReturnable<ActionResult> cir) {
		if (isForbiddenBesideTable(context)) {
			cir.setReturnValue(ActionResult.FAIL);
		}
	}

	/**
	 * Полный блок ставится в клетку, которая для соседнего стола является боковой
	 * (перпендикулярной его facing) — там у столешницы свес.
	 * Неполные блоки (факелы, цветы, плиты и т.п.) свес не перекрывают и разрешены.
	 */
	private static boolean isForbiddenBesideTable(ItemPlacementContext context) {
		ItemStack stack = context.getStack();

		if (!(stack.getItem() instanceof BlockItem blockItem)) {
			return false;
		}

		World world = context.getWorld();
		BlockPos target = context.getBlockPos();
		BlockState placementState = blockItem.getBlock().getPlacementState(context);

		if (placementState == null) {
			placementState = blockItem.getBlock().getDefaultState();
		}

		if (!placementState.isFullCube(world, target)) {
			return false;
		}

		for (Direction direction : Direction.Type.HORIZONTAL) {
			BlockPos tablePos = target.offset(direction);
			BlockState tableState = world.getBlockState(tablePos);

			if (!tableState.isOf(ModBlocks.DISMANTLING_TABLE)) {
				continue;
			}

			Direction facing = tableState.get(HorizontalFacingBlock.FACING);
			Direction fromTableToTarget = direction.getOpposite();

			if (fromTableToTarget == facing.rotateYClockwise()
					|| fromTableToTarget == facing.rotateYCounterclockwise()) {
				return true;
			}
		}

		return false;
	}
}
