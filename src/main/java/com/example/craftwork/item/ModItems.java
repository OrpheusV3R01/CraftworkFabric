package com.example.craftwork.item;

import com.example.craftwork.Craftwork;
import com.example.craftwork.block.ModBlocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModItems {
	public static final Item DISMANTLING_TABLE = Registry.register(
			Registries.ITEM,
			Craftwork.id("dismantling_table"),
			new BlockItem(ModBlocks.DISMANTLING_TABLE, new Item.Settings())
	);

	// Прочность, починка и зачаровываемость берутся из материала архетипа (железо).
	public static final Item HAMMER = Registry.register(
			Registries.ITEM,
			Craftwork.id("hammer"),
			new HammerItem(HammerArchetypes.IRON, new Item.Settings())
	);

	// Клещи: 200 прочности, чинятся железным слитком, кроме разборки брони ни на что не способны.
	public static final Item PLIERS = Registry.register(
			Registries.ITEM,
			Craftwork.id("pliers"),
			new PliersItem(new Item.Settings().maxDamage(200))
	);

	public static final Item IRON_SCRAP = Registry.register(
			Registries.ITEM,
			Craftwork.id("iron_scrap"),
			new Item(new Item.Settings())
	);

	public static final Item METAL_WASTE = Registry.register(
			Registries.ITEM,
			Craftwork.id("metal_waste"),
			new Item(new Item.Settings())
	);

	public static final Item GOLD_SCRAP = Registry.register(
			Registries.ITEM,
			Craftwork.id("gold_scrap"),
			new Item(new Item.Settings())
	);

	public static final Item GOLD_WASTE = Registry.register(
			Registries.ITEM,
			Craftwork.id("gold_waste"),
			new Item(new Item.Settings())
	);

	private ModItems() {
	}

	public static void register() {
	}
}
