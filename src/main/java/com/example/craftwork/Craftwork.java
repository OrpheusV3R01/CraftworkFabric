package com.example.craftwork;

import com.example.craftwork.block.ModBlocks;
import com.example.craftwork.block.entity.ModBlockEntities;
import com.example.craftwork.enchantment.ModEnchantments;
import com.example.craftwork.item.ModItemGroups;
import com.example.craftwork.item.ModItems;
import com.example.craftwork.logic.OreBonusDrops;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Craftwork implements ModInitializer {
	public static final String MOD_ID = "craftwork";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return new Identifier(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModBlocks.register();
		ModItems.register();
		ModBlockEntities.register();
		ModEnchantments.register();
		ModItemGroups.register();
		OreBonusDrops.register();

		LOGGER.info("Craftwork initialized");
	}
}
