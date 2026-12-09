package com.example.craftwork.block;

import com.example.craftwork.Craftwork;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;

public final class ModBlocks {
	public static final Block DISMANTLING_TABLE = Registry.register(
			Registries.BLOCK,
			Craftwork.id("dismantling_table"),
			new DismantlingTableBlock(AbstractBlock.Settings.create()
					.mapColor(MapColor.OAK_TAN)
					.strength(2.5f)
					.sounds(BlockSoundGroup.WOOD)
					.nonOpaque())
	);

	private ModBlocks() {
	}

	// Вызывается из Craftwork.onInitialize, чтобы гарантировать загрузку класса и регистрацию.
	public static void register() {
	}
}
