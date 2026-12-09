package com.example.craftwork.item;

import com.example.craftwork.Craftwork;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.text.Text;

/**
 * Собственная вкладка мода в креативном меню.
 */
public final class ModItemGroups {
	public static final RegistryKey<ItemGroup> CRAFTWORK_KEY = RegistryKey.of(
			Registries.ITEM_GROUP.getKey(),
			Craftwork.id("craftwork"));

	public static final ItemGroup CRAFTWORK = Registry.register(
			Registries.ITEM_GROUP,
			CRAFTWORK_KEY,
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(ModItems.DISMANTLING_TABLE))
					.displayName(Text.translatable("itemGroup.craftwork"))
					.build());

	private ModItemGroups() {
	}

	public static void register() {
		// Порядок добавления задаёт порядок предметов во вкладке.
		ItemGroupEvents.modifyEntriesEvent(CRAFTWORK_KEY).register(entries -> {
			entries.add(ModItems.DISMANTLING_TABLE);
			entries.add(ModItems.HAMMER);
			entries.add(ModItems.PLIERS);
			entries.add(ModItems.IRON_SCRAP);
			entries.add(ModItems.METAL_WASTE);
			entries.add(ModItems.GOLD_SCRAP);
			entries.add(ModItems.GOLD_WASTE);
		});
	}
}
