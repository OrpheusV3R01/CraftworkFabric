package com.example.craftwork.enchantment;

import com.example.craftwork.Craftwork;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModEnchantments {
	public static final Enchantment CRUSHING = Registry.register(
			Registries.ENCHANTMENT,
			Craftwork.id("crushing"),
			new CrushingEnchantment());

	private ModEnchantments() {
	}

	// Вызывается из Craftwork.onInitialize, чтобы гарантировать загрузку класса.
	public static void register() {
	}
}
