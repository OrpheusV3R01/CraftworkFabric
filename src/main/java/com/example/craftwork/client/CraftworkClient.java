package com.example.craftwork.client;

import com.example.craftwork.block.ModBlocks;
import com.example.craftwork.block.entity.ModBlockEntities;
import com.example.craftwork.client.render.DismantlingTableRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;

public class CraftworkClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Модель стола содержит прозрачные области: cutout отсекает их по альфе,
		// иначе прозрачные пиксели затирают соседние блоки.
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DISMANTLING_TABLE, RenderLayer.getCutout());
		BlockEntityRendererRegistry.register(ModBlockEntities.DISMANTLING_TABLE, DismantlingTableRenderer::new);
	}
}
