package com.fdimo.mappreviews.mixin;

import com.fdimo.mappreviews.MapPreviewSync;
import java.util.function.Consumer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerEntity.class)
public abstract class MixinServerEntity {

    @Shadow
    @Final
    private Entity entity;

    @Inject(method = "sendPairingData", at = @At("HEAD"))
    private void mapPreviews$preSyncEntityMaps(ServerPlayer player, Consumer<Packet<ClientGamePacketListener>> broadcast, CallbackInfo ci) {
        if (this.entity instanceof ItemEntity itemEntity) {
            MapPreviewSync.syncStack(player, itemEntity.getItem(), broadcast);
        } else if (this.entity instanceof LivingEntity living) {
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                MapPreviewSync.syncStack(player, living.getItemBySlot(slot), broadcast);
            }
        }
    }
}
