package com.example.craftwork.mixin;

import com.example.craftwork.tag.ModTags;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Молоты пробивают щиты как топоры.
 *
 * Ванильный {@code LivingEntity#disablesShield()} проверяет только {@code AxeItem},
 * а {@code PlayerEntity#takeShieldHit} использует этот метод для отключения щита.
 * Расширяем проверку категорией {@code #craftwork:hammers}.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Inject(method = "disablesShield", at = @At("HEAD"), cancellable = true)
	private void craftwork$hammersDisableShields(CallbackInfoReturnable<Boolean> cir) {
		LivingEntity self = (LivingEntity) (Object) this;

		if (self.getMainHandStack().isIn(ModTags.Items.HAMMERS)) {
			cir.setReturnValue(true);
		}
	}
}
