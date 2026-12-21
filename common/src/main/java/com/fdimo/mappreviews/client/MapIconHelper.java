package com.fdimo.mappreviews.client;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.maps.MapDecoration;

public final class MapIconHelper {

    private static final String EXPLORER_DECORATION_KEY = "+";

    private MapIconHelper() {
    }

    public static boolean isAnyFilledMap(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(Items.FILLED_MAP);
    }

    public static boolean isNormalFilledMap(ItemStack stack) {
        return isAnyFilledMap(stack) && getExplorerMapType(stack) == null;
    }

    public static ExplorerMapType getExplorerMapType(ItemStack stack) {
        if (!isAnyFilledMap(stack)) {
            return null;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("Decorations", Tag.TAG_LIST)) {
            return null;
        }
        ListTag decorations = tag.getList("Decorations", Tag.TAG_COMPOUND);
        for (int i = 0; i < decorations.size(); i++) {
            CompoundTag entry = decorations.getCompound(i);
            if (EXPLORER_DECORATION_KEY.equals(entry.getString("id"))) {
                byte typeId = entry.getByte("type");
                if (typeId == MapDecoration.Type.MONUMENT.getIcon()) {
                    return ExplorerMapType.OCEAN_MONUMENT;
                }
                if (typeId == MapDecoration.Type.MANSION.getIcon()) {
                    return ExplorerMapType.WOODLAND_MANSION;
                }
                if (typeId == MapDecoration.Type.RED_X.getIcon()) {
                    return ExplorerMapType.BURIED_TREASURE;
                }
                return null;
            }
        }
        return null;
    }

    public static float getExplorerMapPredicateValue(ItemStack stack) {
        ExplorerMapType type = getExplorerMapType(stack);
        return type != null ? type.predicateValue() : 0.0F;
    }

    public static String getExplorerMapModelName(ItemStack stack) {
        ExplorerMapType type = getExplorerMapType(stack);
        return type != null ? type.modelName() : null;
    }
}