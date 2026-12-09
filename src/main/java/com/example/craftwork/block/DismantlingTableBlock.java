package com.example.craftwork.block;

import com.example.craftwork.block.entity.DismantlingTableBlockEntity;
import com.example.craftwork.item.HammerItem;
import com.example.craftwork.item.PliersItem;
import com.example.craftwork.logic.DismantlingRules;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DismantlingTableBlock extends BlockWithEntity {
	/**
	 * Форма коллизии и подсветки. Модель шире (x от -4 до 20 px) и выше (y до 17.1 px)
	 * стандартного куба, поэтому стандартный VoxelShape 1×1×1 не подходит.
	 * Собрана из объёмных элементов модели (в пикселях, 16 px = 1 блок).
	 */
	private static final VoxelShape NORTH_SHAPE = createNorthShape();

	private static final Map<Direction, VoxelShape> SHAPES = Map.of(
			Direction.NORTH, NORTH_SHAPE,
			Direction.EAST, rotateY(NORTH_SHAPE, 1),
			Direction.SOUTH, rotateY(NORTH_SHAPE, 2),
			Direction.WEST, rotateY(NORTH_SHAPE, 3));

	public DismantlingTableBlock(Settings settings) {
		super(settings);
		setDefaultState(getDefaultState().with(HorizontalFacingBlock.FACING, Direction.NORTH));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(HorizontalFacingBlock.FACING);
	}

	@Override
	public BlockState getPlacementState(ItemPlacementContext ctx) {
		return getDefaultState().with(HorizontalFacingBlock.FACING, ctx.getHorizontalPlayerFacing().getOpposite());
	}

	/**
	 * Столешница шире блока на 4 px слева и справа (по локальной оси X модели).
	 * Если там стоит полный блок, геометрия стола проходит сквозь него и даёт Z-fighting,
	 * поэтому такую установку запрещаем. Спереди и сзади свеса нет — там ставить можно.
	 */
	@Override
	public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
		Direction facing = state.get(HorizontalFacingBlock.FACING);

		return !isSideObstructed(world, pos, facing.rotateYClockwise())
				&& !isSideObstructed(world, pos, facing.rotateYCounterclockwise());
	}

	private static boolean isSideObstructed(WorldView world, BlockPos pos, Direction direction) {
		BlockPos neighborPos = pos.offset(direction);
		BlockState neighborState = world.getBlockState(neighborPos);

		// Второй такой же стол (по бокам) свесами тоже пересекается — запрещаем.
		return neighborState.isFullCube(world, neighborPos) || neighborState.isOf(ModBlocks.DISMANTLING_TABLE);
	}

	@Override
	public BlockRenderType getRenderType(BlockState state) {
		return BlockRenderType.MODEL;
	}

	@Override
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPES.get(state.get(HorizontalFacingBlock.FACING));
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPES.get(state.get(HorizontalFacingBlock.FACING));
	}

	/**
	 * Один объединённый VoxelShape из объёмных элементов модели по умолчанию (facing=north).
	 */
	private static VoxelShape createNorthShape() {
		double[][] boxes = {
				{-4.0, 13.75, 0.0, 20.0, 16.75, 16.0},
				{-3.0, 0.0, 1.0, 0.0, 14.0, 4.0},
				{16.0, 0.0, 1.0, 19.0, 14.0, 4.0},
				{-3.0, 0.0, 12.0, 0.0, 14.0, 15.0},
				{16.0, 0.0, 12.0, 19.0, 14.0, 15.0},
				{-2.0, 2.0, 2.0, 18.0, 4.0, 14.0},
				{-2.0, 4.0, 4.0, -1.0, 14.0, 12.0},
				{0.0, 4.0, 13.0, 16.0, 14.0, 14.0},
				{0.0, 8.0, 2.5, 16.0, 14.0, 3.5},
				{17.0, 4.0, 4.0, 18.0, 14.0, 12.0},
				{0.0, 4.0, 2.0, 6.0, 8.0, 3.0},
				{3.5, 4.0, 3.0, 4.5, 8.0, 13.0},
				{-1.5, 5.0, 3.0, 3.5, 6.0, 13.0},
				{2.0, 5.5, 1.5, 4.0, 6.5, 2.5}
		};

		VoxelShape shape = VoxelShapes.empty();

		for (double[] b : boxes) {
			shape = VoxelShapes.union(shape, VoxelShapes.cuboid(
					b[0] / 16.0, b[1] / 16.0, b[2] / 16.0,
					b[3] / 16.0, b[4] / 16.0, b[5] / 16.0));
		}

		return shape.simplify();
	}

	/**
	 * Поворачивает форму на 90° по часовой стрелке (вид сверху) — так же,
	 * как blockstate поворачивает модель через "y": 90 при смене facing.
	 */
	private static VoxelShape rotateY(VoxelShape shape, int quarterTurns) {
		List<Box> boxes = new ArrayList<>();
		shape.forEachBox((x1, y1, z1, x2, y2, z2) -> boxes.add(new Box(x1, y1, z1, x2, y2, z2)));
		VoxelShape result = VoxelShapes.empty();

		for (Box box : boxes) {
			double x1 = box.minX;
			double y1 = box.minY;
			double z1 = box.minZ;
			double x2 = box.maxX;
			double y2 = box.maxY;
			double z2 = box.maxZ;

			for (int i = 0; i < quarterTurns; i++) {
				double nx1 = 1.0 - z2;
				double nx2 = 1.0 - z1;
				double nz1 = x1;
				double nz2 = x2;
				x1 = nx1;
				x2 = nx2;
				z1 = nz1;
				z2 = nz2;
			}

			result = VoxelShapes.union(result, VoxelShapes.cuboid(x1, y1, z1, x2, y2, z2));
		}

		return result;
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new DismantlingTableBlockEntity(pos, state);
	}

	@Override
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		// Вся логика выполняется на сервере, клиент только проигрывает взмах.
		if (world.isClient) {
			return ActionResult.SUCCESS;
		}

		BlockEntity blockEntity = world.getBlockEntity(pos);

		if (!(blockEntity instanceof DismantlingTableBlockEntity table)) {
			return ActionResult.PASS;
		}

		ItemStack held = player.getStackInHand(hand);
		ItemStack stored = table.getItem();

		if (stored.isEmpty()) {
			return placeItem(world, table, player, held);
		}

		if (held.getItem() instanceof HammerItem) {
			return useTool(world, pos, table, player, hand, held, stored, DismantlingRules.Tool.HAMMER);
		}

		if (held.getItem() instanceof PliersItem) {
			return useTool(world, pos, table, player, hand, held, stored, DismantlingRules.Tool.PLIERS);
		}

		return swapItem(table, player, held, stored);
	}

	/**
	 * Пустой стол: кладём один предмет из руки, включая сам молот.
	 */
	private ActionResult placeItem(World world, DismantlingTableBlockEntity table, PlayerEntity player, ItemStack held) {
		if (held.isEmpty()) {
			return ActionResult.PASS;
		}

		ItemStack placed = held.copy();
		placed.setCount(1);

		if (!player.getAbilities().creativeMode) {
			held.decrement(1);
		}

		table.setItem(placed);
		world.playSound(null, table.getPos(), SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.BLOCKS, 0.8f, 1.0f);

		return ActionResult.SUCCESS;
	}

	/**
	 * Подходящий инструмент в руке и предмет на столе: разбираем либо показываем предупреждение.
	 * Молот разбирает инструменты, клещи — броню.
	 */
	private ActionResult useTool(World world, BlockPos pos, DismantlingTableBlockEntity table,
			PlayerEntity player, Hand hand, ItemStack tool, ItemStack stored, DismantlingRules.Tool toolType) {
		if (!DismantlingRules.canDismantle(stored) || DismantlingRules.requiredTool(stored) != toolType) {
			player.sendMessage(Text.translatable("message.craftwork.cannot_dismantle"), true);
			return ActionResult.SUCCESS;
		}

		// Считаем результат до очистки стола — там ещё лежат данные о прочности.
		int scrap = DismantlingRules.scrapCount(stored);
		int waste = 1 + world.random.nextInt(3);
		int sticks = DismantlingRules.stickCount(stored);
		Item scrapItem = DismantlingRules.scrapItem(stored);
		Item wasteItem = DismantlingRules.wasteItem(stored);

		table.setItem(ItemStack.EMPTY);

		spawnDrop(world, pos, new ItemStack(scrapItem, scrap));
		spawnDrop(world, pos, new ItemStack(wasteItem, waste));

		if (sticks > 0) {
			spawnDrop(world, pos, new ItemStack(Items.STICK, sticks));
		}

		if (!player.getAbilities().creativeMode) {
			tool.damage(1, player, broken -> broken.sendToolBreakStatus(hand));
		}

		// Молот бьёт по наковальне, клещи звенят цепью.
		SoundEvent sound = toolType == DismantlingRules.Tool.HAMMER
				? SoundEvents.BLOCK_ANVIL_USE
				: SoundEvents.BLOCK_CHAIN_BREAK;

		world.playSound(null, pos, sound, SoundCategory.BLOCKS,
				0.7f, 0.9f + world.random.nextFloat() * 0.2f);

		return ActionResult.SUCCESS;
	}

	/**
	 * Не инструмент разбора: меняем предмет на столе на предмет из руки.
	 * Пустая рука просто забирает предмет.
	 */
	private ActionResult swapItem(DismantlingTableBlockEntity table, PlayerEntity player, ItemStack held, ItemStack stored) {
		if (held.isEmpty()) {
			table.setItem(ItemStack.EMPTY);
		} else {
			ItemStack placed = held.copy();
			placed.setCount(1);

			if (!player.getAbilities().creativeMode) {
				held.decrement(1);
			}

			table.setItem(placed);
		}

		player.getInventory().offerOrDrop(stored);

		return ActionResult.SUCCESS;
	}

	private static void spawnDrop(World world, BlockPos pos, ItemStack stack) {
		if (stack.isEmpty()) {
			return;
		}

		ItemEntity item = new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, stack);
		item.setVelocity((world.random.nextDouble() - 0.5) * 0.10, 0.15, (world.random.nextDouble() - 0.5) * 0.10);
		world.spawnEntity(item);
	}

	@Override
	public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
		// При разрушении или замене блока возвращаем лежащий на столе предмет.
		if (!state.isOf(newState.getBlock())) {
			BlockEntity blockEntity = world.getBlockEntity(pos);

			if (blockEntity instanceof DismantlingTableBlockEntity table) {
				ItemStack stack = table.getItem();

				if (!stack.isEmpty()) {
					Block.dropStack(world, pos, stack);
				}
			}
		}

		super.onStateReplaced(state, world, pos, newState, moved);
	}
}
