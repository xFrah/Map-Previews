package com.fdimo.mappreviews.mixin;

import com.fdimo.mappreviews.Constants;
import com.fdimo.mappreviews.client.MapIconHelper;
import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemProperties.class)
public abstract class MixinItemProperties {

    @Shadow
    @Final
    private static Map<Item, Map<ResourceLocation, ItemPropertyFunction>> PROPERTIES;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void mapPreviews$registerExplorerMapProperty(CallbackInfo ci) {
        ClampedItemPropertyFunction fn = (stack, level, entity, seed) -> MapIconHelper.getExplorerMapPredicateValue(stack);
        PROPERTIES.computeIfAbsent(Items.FILLED_MAP, k -> Maps.newHashMap())
                .put(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "explorer_map_type"), fn);
    }
}