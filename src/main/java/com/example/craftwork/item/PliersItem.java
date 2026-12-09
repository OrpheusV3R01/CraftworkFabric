package com.example.craftwork.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/**
 * Клещи — инструмент для разборки брони. Кроме разборки функционала не имеет:
 * урона не наносит, блоки не ломает. Чинятся железным слитком.
 */
public class PliersItem extends Item {
	public PliersItem(Settings settings) {
		super(settings);
	}

	@Override
	public boolean canRepair(ItemStack stack, ItemStack ingredient) {
		return ingredient.isOf(Items.IRON_INGOT);
	}
}
