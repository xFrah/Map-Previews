package com.fdimo.mappreviews.client;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.MapDecorations;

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
        MapDecorations decorations = stack.get(DataComponents.MAP_DECORATIONS);
        if (decorations == null) {
            return null;
        }
        MapDecorations.Entry entry = decorations.decorations().get(EXPLORER_DECORATION_KEY);
        if (entry == null) {
            return null;
        }
        return entry.type().unwrapKey()
                .map(key -> ExplorerMapType.fromDecorationPath(key.identifier().getPath()))
                .orElse(null);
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