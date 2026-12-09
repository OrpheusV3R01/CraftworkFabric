package com.example.craftwork.item;

import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;

/**
 * Материал молота: все характеристики базового материала, но с собственной прочностью.
 * Молот хрупче соответствующей кирки, поэтому прочность задаётся отдельно.
 */
public final class HammerToolMaterial implements ToolMaterial {
	private final ToolMaterial base;
	private final int durability;

	public HammerToolMaterial(ToolMaterial base, int durability) {
		this.base = base;
		this.durability = durability;
	}

	@Override
	public int getDurability() {
		return durability;
	}

	@Override
	public float getMiningSpeedMultiplier() {
		return base.getMiningSpeedMultiplier();
	}

	@Override
	public float getAttackDamage() {
		return base.getAttackDamage();
	}

	@Override
	public int getMiningLevel() {
		return base.getMiningLevel();
	}

	@Override
	public int getEnchantability() {
		return base.getEnchantability();
	}

	@Override
	public Ingredient getRepairIngredient() {
		return base.getRepairIngredient();
	}
}
