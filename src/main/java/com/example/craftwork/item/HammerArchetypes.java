package com.example.craftwork.item;

import net.minecraft.item.ToolMaterial;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.tag.BlockTags;

/**
 * Готовые архетипы молотов. Новый молот описывается одной константой.
 */
public final class HammerArchetypes {
	/**
	 * Молот хрупче соответствующей кирки: 80% её прочности
	 * (у железной кирки 250 — у железного молота 200).
	 */
	private static final float DURABILITY_FRACTION = 0.8f;

	/**
	 * Железный молот: характеристики железа (починка железным слитком,
	 * скорость добычи 6, зачаровываемость 14), 10 урона и 0.8 удара в секунду
	 * (у железного топора 0.9 — молот чуть медленнее). Добывает камень как кирка.
	 */
	public static final HammerArchetype IRON = new HammerArchetype(
			withHammerDurability(ToolMaterials.IRON),
			10.0f,
			-3.2f,
			BlockTags.PICKAXE_MINEABLE);

	private HammerArchetypes() {
	}

	private static ToolMaterial withHammerDurability(ToolMaterial base) {
		return new HammerToolMaterial(base, Math.round(base.getDurability() * DURABILITY_FRACTION));
	}
}
