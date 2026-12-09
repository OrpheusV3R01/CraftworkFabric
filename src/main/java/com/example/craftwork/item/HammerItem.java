package com.example.craftwork.item;

import net.minecraft.item.MiningToolItem;

/**
 * Молот — переиспользуемое оружие/инструмент архетипа {@link HammerArchetype}.
 *
 * Категория «Молот» задаётся тегом {@code #craftwork:hammers}: по нему работают
 * пробивание щитов и зачарование «Сокрушение», поэтому новый молот достаточно
 * зарегистрировать и добавить в тег.
 */
public class HammerItem extends MiningToolItem {
	public HammerItem(HammerArchetype archetype, Settings settings) {
		super(
				archetype.attackDamageModifier(),
				archetype.attackSpeed(),
				archetype.material(),
				archetype.mineableTag(),
				settings);
	}
}
