package com.example.craftwork.logic;

import com.example.craftwork.enchantment.ModEnchantments;
import com.example.craftwork.tag.ModTags;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;

/**
 * Расчёт бонуса зачарования «Сокрушение».
 *
 * Время последнего удара молотом хранится в NBT самого предмета, поэтому у каждого
 * молота (и каждого игрока) своё восстановление. Бонус начисляется только на сервере
 * и добавляется к урону того же удара — до расчёта брони и поглощения.
 */
public final class CrushingLogic {
	/** NBT-ключ метки времени последнего удара (мировое время в тиках). */
	private static final String LAST_ATTACK_KEY = "craftwork:last_attack";

	/** Доля восстановления, ниже которой бонуса нет: быстрые повторные удары не усиливаются. */
	private static final float MIN_RECOVERY_FRACTION = 0.9f;

	/** Бонус за уровень при полном восстановлении (I +10%, II +20%, III +30%). */
	private static final float BONUS_PER_LEVEL = 0.10f;

	private CrushingLogic() {
	}

	/**
	 * Возвращает урон удара с бонусом «Сокрушения» (или исходный урон, если бонуса нет).
	 */
	public static float applyCrushingBonus(PlayerEntity player, float amount) {
		if (player.getWorld().isClient()) {
			return amount;
		}

		ItemStack stack = player.getMainHandStack();

		if (!stack.isIn(ModTags.Items.HAMMERS)) {
			return amount;
		}

		long now = player.getWorld().getTime();
		NbtCompound nbt = stack.getNbt();
		boolean hadPreviousStrike = nbt != null && nbt.contains(LAST_ATTACK_KEY);

		// Читаем метку до записи: getOrCreateNbt() возвращает тот же объект NBT.
		long lastAttack = hadPreviousStrike ? nbt.getLong(LAST_ATTACK_KEY) : 0L;

		stack.getOrCreateNbt().putLong(LAST_ATTACK_KEY, now);

		int level = EnchantmentHelper.getLevel(ModEnchantments.CRUSHING, stack);

		if (level <= 0) {
			return amount;
		}

		float recovery = hadPreviousStrike
				? MathHelper.clamp((float) (now - lastAttack) / fullRecoveryTicks(player), 0.0f, 1.0f)
				: 1.0f;

		if (recovery < MIN_RECOVERY_FRACTION) {
			return amount;
		}

		float ramp = (recovery - MIN_RECOVERY_FRACTION) / (1.0f - MIN_RECOVERY_FRACTION);
		float bonus = BONUS_PER_LEVEL * level * ramp;

		return amount * (1.0f + bonus);
	}

	/**
	 * Полное восстановление в тиках: базовая скорость игрока 4.0 и модификатор текущего оружия.
	 */
	private static float fullRecoveryTicks(PlayerEntity player) {
		float attacksPerSecond = (float) player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED);
		return attacksPerSecond > 0.0f ? 20.0f / attacksPerSecond : 20.0f;
	}
}
