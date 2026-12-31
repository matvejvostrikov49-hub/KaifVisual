package ru.kaifvisual.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.kaifvisual.module.ModuleManager;
import ru.kaifvisual.module.impl.HitColorModule;

@Mixin(Entity.class)
public abstract class EntityHitboxMixin {
    @Inject(method = "getTargetingMargin", at = @At("RETURN"), cancellable = true)
    private void kaifvisual$expandPlayerTargetingMargin(CallbackInfoReturnable<Float> cir) {
        Entity entity = (Entity) (Object) this;
        if (!(entity instanceof PlayerEntity) || !entity.getWorld().isClient) return;

        HitColorModule module = ModuleManager.get(HitColorModule.class);
        if (module == null || !module.isEnabled()) return;

        cir.setReturnValue(cir.getReturnValue() + module.expansion());
    }
}