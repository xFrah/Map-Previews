package com.fdimo.mappreviews.client;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;

public final class MapIconHelper {

    private MapIconHelper() {
    }

    public static boolean isAnyFilledMap(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof MapItem;
    }

    public static boolean isNormalFilledMap(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(Items.FILLED_MAP);
    }

    public static ExplorerMapType getExplorerMapType(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        if (stack.is(Items.OCEAN_MONUMENT_MAP)) return ExplorerMapType.OCEAN_MONUMENT;
        if (stack.is(Items.WOODLAND_MANSION_MAP)) return ExplorerMapType.WOODLAND_MANSION;
        if (stack.is(Items.BURIED_TREASURE_MAP)) return ExplorerMapType.BURIED_TREASURE;
        if (stack.is(Items.BURIED_TRIAL_CHAMBERS_MAP)) return ExplorerMapType.TRIAL_CHAMBERS;
        if (stack.is(Items.JUNGLE_PYRAMID_MAP)) return ExplorerMapType.JUNGLE_PYRAMID;
        if (stack.is(Items.SWAMP_HUT_MAP)) return ExplorerMapType.SWAMP_HUT;
        if (stack.is(Items.DESERT_VILLAGE_MAP)) return ExplorerMapType.DESERT_VILLAGE;
        if (stack.is(Items.PLAINS_VILLAGE_MAP)) return ExplorerMapType.PLAINS_VILLAGE;
        if (stack.is(Items.SAVANNA_VILLAGE_MAP)) return ExplorerMapType.SAVANNA_VILLAGE;
        if (stack.is(Items.SNOWY_VILLAGE_MAP)) return ExplorerMapType.SNOWY_VILLAGE;
        if (stack.is(Items.TAIGA_VILLAGE_MAP)) return ExplorerMapType.TAIGA_VILLAGE;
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