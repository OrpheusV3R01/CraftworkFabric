package com.example.craftwork.enchantment;

import com.example.craftwork.tag.ModTags;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

/**
 * «Сокрушение» (Crushing) — зачарование молотов.
 *
 * Усиливает удар в зависимости от времени, прошедшего с предыдущей атаки молотом.
 * Сам расчёт бонуса — в {@code CrushingLogic}; здесь только правила зачарования.
 */
public class CrushingEnchantment extends Enchantment {
	private static final int MAX_LEVEL = 3;

	public CrushingEnchantment() {
		super(Enchantment.Rarity.UNCOMMON, EnchantmentTarget.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
	}

	/**
	 * Доступно только предметам категории «Молот» — независимо от материала.
	 */
	@Override
	public boolean isAcceptableItem(ItemStack stack) {
		return stack.isIn(ModTags.Items.HAMMERS);
	}

	@Override
	public int getMaxLevel() {
		return MAX_LEVEL;
	}

	@Override
	public int getMinPower(int level) {
		return 5 + (level - 1) * 9;
	}

	@Override
	public int getMaxPower(int level) {
		return getMinPower(level) + 20;
	}
}
