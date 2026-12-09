package com.example.craftwork.block.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.math.BlockPos;

public class DismantlingTableBlockEntity extends BlockEntity {
	private static final String ITEM_KEY = "Item";
	private static final String EMPTY_KEY = "Empty";

	private ItemStack item = ItemStack.EMPTY;

	public DismantlingTableBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.DISMANTLING_TABLE, pos, state);
	}

	public ItemStack getItem() {
		return item;
	}

	/**
	 * Кладёт предмет на стол. Вызывать только на серверной стороне.
	 */
	public void setItem(ItemStack stack) {
		this.item = stack;
		markDirty();
	}

	/**
	 * Любое изменение данных BlockEntity должно уйти клиентам, иначе рендер предмета
	 * останется висеть после разбора или забирания.
	 */
	@Override
	public void markDirty() {
		super.markDirty();

		if (world != null && !world.isClient) {
			world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_ALL);
		}
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);

		if (!item.isEmpty()) {
			nbt.put(ITEM_KEY, item.writeNbt(new NbtCompound()));
		}
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);

		item = nbt.contains(ITEM_KEY) ? ItemStack.fromNbt(nbt.getCompound(ITEM_KEY)) : ItemStack.EMPTY;
	}

	@Override
	public NbtCompound toInitialChunkDataNbt() {
		NbtCompound nbt = createNbt();
		// Клиент пропускает BlockEntityUpdateS2CPacket с пустым NBT, поэтому
		// всегда кладём служебный флаг — иначе очистка стола не доходит до клиента.
		nbt.putBoolean(EMPTY_KEY, item.isEmpty());
		return nbt;
	}

	@Override
	public Packet<ClientPlayPacketListener> toUpdatePacket() {
		return BlockEntityUpdateS2CPacket.create(this);
	}
}
