package com.example.craftwork.logic;

import com.example.craftwork.item.ModItems;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/**
 * Данные и расчёты разборки. Инструменты разбираются молотом,
 * броня — клещами. Результат зависит от материала и остаточной прочности.
 */
public final class DismantlingRules {
	/**
	 * Инструмент, которым выполняется разборка.
	 */
	public enum Tool {
		HAMMER,
		PLIERS
	}

	/**
	 * Правило разборки: нужный инструмент, лом, отходы, база лома и число палок.
	 */
	private record Entry(Tool tool, Item scrap, Item waste, int baseScrap, int sticks) {
	}

	/**
	 * База лома брони повторяет затраты крафта: слитки*3 + 1.
	 * Шлем 5 -> 16, нагрудник 8 -> 25, поножи 7 -> 22, ботинки 4 -> 13.
	 */
	private static final int ARMOR_HELMET_SCRAP = 16;
	private static final int ARMOR_CHESTPLATE_SCRAP = 25;
	private static final int ARMOR_LEGGINGS_SCRAP = 22;
	private static final int ARMOR_BOOTS_SCRAP = 13;

	private static final Map<Item, Entry> ENTRIES = createEntries();

	private DismantlingRules() {
	}

	private static Map<Item, Entry> createEntries() {
		Map<Item, Entry> entries = new HashMap<>();

		// Инструменты — молот. База зависит от затраченного железа:
		// 3 слитка -> 10, 2 слитка -> 7. Палка возвращается одна.
		addTool(entries, Items.IRON_PICKAXE, 10);
		addTool(entries, Items.IRON_AXE, 10);
		addTool(entries, Items.IRON_SHOVEL, 10);
		addTool(entries, Items.IRON_HOE, 7);
		addTool(entries, Items.IRON_SWORD, 7);

		// Железная и кольчужная броня — клещи, железный лом. Палок в крафте нет.
		addArmorSet(entries,
				Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS,
				ModItems.IRON_SCRAP, ModItems.METAL_WASTE);
		addArmorSet(entries,
				Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS,
				ModItems.IRON_SCRAP, ModItems.METAL_WASTE);

		// Золотая броня — клещи, золотой лом.
		addArmorSet(entries,
				Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS,
				ModItems.GOLD_SCRAP, ModItems.GOLD_WASTE);

		return Map.copyOf(entries);
	}

	private static void addTool(Map<Item, Entry> entries, Item item, int baseScrap) {
		entries.put(item, new Entry(Tool.HAMMER, ModItems.IRON_SCRAP, ModItems.METAL_WASTE, baseScrap, 1));
	}

	private static void addArmorSet(Map<Item, Entry> entries, Item helmet, Item chestplate, Item leggings, Item boots,
			Item scrap, Item waste) {
		entries.put(helmet, new Entry(Tool.PLIERS, scrap, waste, ARMOR_HELMET_SCRAP, 0));
		entries.put(chestplate, new Entry(Tool.PLIERS, scrap, waste, ARMOR_CHESTPLATE_SCRAP, 0));
		entries.put(leggings, new Entry(Tool.PLIERS, scrap, waste, ARMOR_LEGGINGS_SCRAP, 0));
		entries.put(boots, new Entry(Tool.PLIERS, scrap, waste, ARMOR_BOOTS_SCRAP, 0));
	}

	private static Entry entryFor(ItemStack stack) {
		return stack.isEmpty() ? null : ENTRIES.get(stack.getItem());
	}

	public static boolean canDismantle(ItemStack stack) {
		return entryFor(stack) != null;
	}

	/**
	 * Инструмент, которым можно разобрать предмет, либо null, если предмет не разбирается.
	 */
	public static Tool requiredTool(ItemStack stack) {
		Entry entry = entryFor(stack);
		return entry != null ? entry.tool() : null;
	}

	/**
	 * Лом, выпадающий при разборке (железный или золотой), либо null.
	 */
	public static Item scrapItem(ItemStack stack) {
		Entry entry = entryFor(stack);
		return entry != null ? entry.scrap() : null;
	}

	/**
	 * Отходы, выпадающие при разборке (металлические или золотые), либо null.
	 */
	public static Item wasteItem(ItemStack stack) {
		Entry entry = entryFor(stack);
		return entry != null ? entry.waste() : null;
	}

	/**
	 * Количество палок, выпадающих при разборке. У инструментов одна, у брони ноль.
	 */
	public static int stickCount(ItemStack stack) {
		Entry entry = entryFor(stack);
		return entry != null ? entry.sticks() : 0;
	}

	/**
	 * Количество лома с учётом остаточной прочности. Минимум 1.
	 */
	public static int scrapCount(ItemStack stack) {
		Entry entry = entryFor(stack);

		if (entry == null) {
			return 0;
		}

		double multiplier;

		double remaining = remainingDurability(stack);

		if (remaining <= 0.0) {
			multiplier = 0.20;
		} else if (remaining <= 25.0) {
			multiplier = 0.40;
		} else if (remaining <= 50.0) {
			multiplier = 0.65;
		} else if (remaining <= 75.0) {
			multiplier = 0.85;
		} else {
			multiplier = 1.0;
		}

		return Math.max(1, (int) Math.floor(entry.baseScrap() * multiplier));
	}

	/**
	 * Остаточная прочность в процентах (0–100). Предмет без прочности считается целым.
	 */
	private static double remainingDurability(ItemStack stack) {
		if (!stack.isDamageable() || stack.getMaxDamage() <= 0) {
			return 100.0;
		}

		return (stack.getMaxDamage() - stack.getDamage()) * 100.0 / stack.getMaxDamage();
	}
}
