package com.example.craftwork.mixin;

import com.example.craftwork.logic.CrushingLogic;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Подмешивает бонус «Сокрушения» в основной удар {@code PlayerEntity#attack}.
 *
 * Редирект стоит на вызове {@code Entity#damage} — это ровно тот момент, когда урон
 * уже рассчитан (зачарования, крит, заряд атаки) и ещё не применены броня и поглощение.
 * Свип-удар идёт через {@code LivingEntity#damage} и этим редиректом не затрагивается.
 */
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityAttackMixin {
	@Redirect(
			method = "attack",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/entity/Entity;damage(Lnet/minecraft/entity/damage/DamageSource;F)Z"))
	private boolean craftwork$applyCrushingBonus(Entity target, DamageSource source, float amount) {
		PlayerEntity player = (PlayerEntity) (Object) this;
		return target.damage(source, CrushingLogic.applyCrushingBonus(player, amount));
	}
}
