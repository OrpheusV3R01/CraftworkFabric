package com.example.craftwork.tag;

import com.example.craftwork.Craftwork;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

/**
 * Теги мода. Тег {@code #craftwork:hammers} — категория «Молот»: по нему
 * определяются подходящие для зачарования «Сокрушение» и пробивающие щиты предметы.
 */
public final class ModTags {
	private ModTags() {
	}

	public static final class Items {
		public static final TagKey<Item> HAMMERS = TagKey.of(RegistryKeys.ITEM, Craftwork.id("hammers"));

		private Items() {
		}
	}
}
