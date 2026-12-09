package com.example.craftwork.client.render;

import com.example.craftwork.block.entity.DismantlingTableBlockEntity;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.World;

/**
 * Статичный рендер предмета на рабочей поверхности стола: без покачивания и вращения.
 */
public class DismantlingTableRenderer implements BlockEntityRenderer<DismantlingTableBlockEntity> {
	/**
	 * Верх рабочей поверхности в модели стола — 16.75 px = 1.046875 блока.
	 * Поднимаем предмет чуть выше, чтобы он лежал на столешнице, а не утопал в ней.
	 */
	private static final float TABLETOP_HEIGHT = 16.75f / 16.0f;
	private static final float ITEM_HEIGHT = TABLETOP_HEIGHT + 0.004f;
	private static final float ITEM_SCALE = 0.55f;

	public DismantlingTableRenderer(BlockEntityRendererFactory.Context context) {
	}

	@Override
	public void render(DismantlingTableBlockEntity entity, float tickDelta, MatrixStack matrices,
			VertexConsumerProvider vertexConsumers, int light, int overlay) {
		ItemStack stack = entity.getItem();

		if (stack.isEmpty()) {
			return;
		}

		World world = entity.getWorld();

		if (world == null) {
			return;
		}

		Direction facing = entity.getCachedState().get(HorizontalFacingBlock.FACING);

		if (facing == null) {
			facing = Direction.NORTH;
		}

		matrices.push();
		matrices.translate(0.5, ITEM_HEIGHT, 0.5);
		// Разворачиваем предмет по направлению стола, затем кладём его плашмя.
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(facing.asRotation()));
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0f));
		matrices.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
		MinecraftClient.getInstance().getItemRenderer().renderItem(
				stack, ModelTransformationMode.FIXED, light, overlay, matrices, vertexConsumers, world, 0);
		matrices.pop();
	}
}
