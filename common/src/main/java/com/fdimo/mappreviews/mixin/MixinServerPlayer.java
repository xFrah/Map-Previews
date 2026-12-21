package com.fdimo.mappreviews.mixin;

import com.fdimo.mappreviews.MapPreviewSync;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ContainerSynchronizer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer {

    @ModifyArg(
            method = "initMenu",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;setSynchronizer(Lnet/minecraft/world/inventory/ContainerSynchronizer;)V"
            ),
            index = 0
    )
    private ContainerSynchronizer mapPreviews$wrapContainerSynchronizer(ContainerSynchronizer original) {
        return MapPreviewSync.wrapSynchronizer((ServerPlayer) (Object) this, original);
    }
}
