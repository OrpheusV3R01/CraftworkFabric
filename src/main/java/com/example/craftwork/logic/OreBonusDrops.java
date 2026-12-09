package com.example.craftwork.logic;

import com.example.craftwork.tag.ModTags;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.BlockTags;

/**
 * Дополнительный дроп молота: за железную или золотую руду с шансом 15%
 * выпадает ещё и самородок соответствующего металла — помимо обычного дропа руды.
 */
public final class OreBonusDrops {
	private static final float NUGGET_CHANCE = 0.15f;

	private OreBonusDrops() {
	}

	public static void register() {
		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			if (world.isClient() || player.isCreative()) {
				return;
			}

			if (!player.getMainHandStack().isIn(ModTags.Items.HAMMERS)) {
				return;
			}

			Item nugget = nuggetFor(state);

			if (nugget == null || player.getRandom().nextFloat() >= NUGGET_CHANCE) {
				return;
			}

			Block.dropStack(world, pos, new ItemStack(nugget));
		});
	}

	private static Item nuggetFor(BlockState state) {
		if (state.isIn(BlockTags.IRON_ORES)) {
			return Items.IRON_NUGGET;
		}

		if (state.isIn(BlockTags.GOLD_ORES)) {
			return Items.GOLD_NUGGET;
		}

		return null;
	}
}
