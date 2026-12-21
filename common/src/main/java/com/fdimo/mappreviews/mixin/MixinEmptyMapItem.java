package com.fdimo.mappreviews.mixin;

import com.fdimo.mappreviews.MapPreviewSync;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EmptyMapItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EmptyMapItem.class)
public abstract class MixinEmptyMapItem {

    @ModifyVariable(
            method = "use",
            at = @At(value = "STORE"),
            ordinal = 1
    )
    private ItemStack mapPreviews$initializeCreatedMap(ItemStack map, Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel) {
            MapPreviewSync.initializeNewMap(serverLevel, player, map);
        }
        return map;
    }
}
