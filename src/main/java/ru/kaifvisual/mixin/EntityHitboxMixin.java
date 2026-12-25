package ru.kaifvisual.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.kaifvisual.module.ModuleManager;
import ru.kaifvisual.module.impl.HitColorModule;

@Mixin(Entity.class)
public abstract class EntityHitboxMixin {
    @Inject(method = "getBoundingBox", at = @At("RETURN"), cancellable = true)
    private void kaifvisual$expandPlayerHitbox(CallbackInfoReturnable<Box> cir) {
        Entity entity = (Entity) (Object) this;
        if (!(entity instanceof PlayerEntity) || !entity.getWorld().isClient) return;

        HitColorModule module = ModuleManager.get(HitColorModule.class);
        if (module == null || !module.isEnabled()) return;

        double expansion = module.expansion();
        if (expansion <= 0.0) return;
        cir.setReturnValue(cir.getReturnValue().expand(expansion, 0.0, expansion));
    }
}
