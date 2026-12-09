package com.example.craftwork.item;

import net.minecraft.block.Block;
import net.minecraft.item.ToolMaterial;
import net.minecraft.registry.tag.TagKey;

/**
 * Архетип молота: общие параметры оружия/инструмента, которые наследуют все молоты.
 *
 * @param material       материал инструмента (прочность, скорость добычи, починка, зачаровываемость)
 * @param combinedDamage итоговый урон в единицах (1 = полсердца), как в подсказке предмета
 * @param attackSpeed    модификатор скорости атаки, как у ванильных инструментов
 * @param mineableTag    тег блоков, которые молот добывает с полной скоростью
 */
public record HammerArchetype(
		ToolMaterial material,
		float combinedDamage,
		float attackSpeed,
		TagKey<Block> mineableTag) {

	/**
	 * Модификатор урона для {@code MiningToolItem}. ToolItem сам добавит
	 * {@code material.getAttackDamage()}, а игрок — 1.0 базового урона руки.
	 */
	public float attackDamageModifier() {
		return combinedDamage - 1.0f - material.getAttackDamage();
	}
}
