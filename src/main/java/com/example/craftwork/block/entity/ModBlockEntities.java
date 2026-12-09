package com.example.craftwork.block.entity;

import com.example.craftwork.Craftwork;
import com.example.craftwork.block.ModBlocks;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModBlockEntities {
	public static final BlockEntityType<DismantlingTableBlockEntity> DISMANTLING_TABLE =
			Registry.register(
					Registries.BLOCK_ENTITY_TYPE,
					Craftwork.id("dismantling_table"),
					FabricBlockEntityTypeBuilder.create(DismantlingTableBlockEntity::new, ModBlocks.DISMANTLING_TABLE).build()
			);

	private ModBlockEntities() {
	}

	public static void register() {
	}
}
