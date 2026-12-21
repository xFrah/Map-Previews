package com.fdimo.mappreviews;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.inventory.RemoteSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public final class MapPreviewSync {

    private static final Map<ServerPlayer, Map<Integer, Integer>> SYNCED_HASHES = Collections.synchronizedMap(new WeakHashMap<>());

    private MapPreviewSync() {
    }

    public static void initializeNewMap(ServerLevel level, Player player, ItemStack mapStack) {
        if (mapStack == null || mapStack.isEmpty() || !(mapStack.getItem() instanceof MapItem mapItem)) {
            return;
        }
        MapId mapId = mapStack.get(DataComponents.MAP_ID);
        if (mapId == null) {
            return;
        }
        MapItemSavedData data = MapItem.getSavedData(mapId, level);
        if (data == null) {
            return;
        }
        mapItem.update(level, player, data);
        if (player instanceof ServerPlayer serverPlayer) {
            syncStack(serverPlayer, mapStack);
        }
    }

    public static void syncStack(ServerPlayer player, ItemStack stack) {
        syncStack(player, stack, packet -> player.connection.send(packet));
    }

    @SuppressWarnings("unchecked")
    public static void syncStack(ServerPlayer player, ItemStack stack, Consumer<Packet<ClientGamePacketListener>> sender) {
        if (player == null || stack == null || stack.isEmpty() || !stack.is(Items.FILLED_MAP)) {
            return;
        }
        MapId mapId = stack.get(DataComponents.MAP_ID);
        if (mapId == null) {
            return;
        }
        MapItemSavedData data = MapItem.getSavedData(mapId, player.level());
        if (data == null || data.colors == null) {
            return;
        }
        int hash = Arrays.hashCode(data.colors);
        Map<Integer, Integer> synced = SYNCED_HASHES.computeIfAbsent(player, p -> new HashMap<>());
        Integer prevHash = synced.put(mapId.id(), hash);
        if (prevHash != null && prevHash == hash) {
            return;
        }
        MapItemSavedData.MapPatch patch = new MapItemSavedData.MapPatch(0, 0, 128, 128, data.colors.clone());
        Packet<ClientGamePacketListener> packet = new ClientboundMapItemDataPacket(
                mapId, data.scale, data.locked, null, patch
        );
        sender.accept(packet);
    }

    public static ContainerSynchronizer wrapSynchronizer(ServerPlayer player, ContainerSynchronizer delegate) {
        return new ContainerSynchronizer() {
            @Override
            public void sendInitialData(AbstractContainerMenu container, List<ItemStack> slotItems, ItemStack carried, int[] dataSlots) {
                for (ItemStack stack : slotItems) {
                    syncStack(player, stack);
                }
                syncStack(player, carried);
                delegate.sendInitialData(container, slotItems, carried, dataSlots);
            }

            @Override
            public void sendSlotChange(AbstractContainerMenu container, int slotIndex, ItemStack itemStack) {
                syncStack(player, itemStack);
                delegate.sendSlotChange(container, slotIndex, itemStack);
            }

            @Override
            public void sendCarriedChange(AbstractContainerMenu container, ItemStack itemStack) {
                syncStack(player, itemStack);
                delegate.sendCarriedChange(container, itemStack);
            }

            @Override
            public void sendDataChange(AbstractContainerMenu container, int id, int value) {
                delegate.sendDataChange(container, id, value);
            }

            @Override
            public RemoteSlot createSlot() {
                return delegate.createSlot();
            }
        };
    }
}
