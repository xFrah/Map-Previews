package com.fdimo.mappreviews.mixin;

import com.fdimo.mappreviews.Constants;
import com.fdimo.mappreviews.client.ExplorerMapTypeProperty;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SelectItemModelProperties.class)
public abstract class MixinSelectItemModelProperties {

    @Shadow
    @Final
    private static ExtraCodecs.LateBoundIdMapper<Identifier, SelectItemModelProperty.Type<?, ?>> ID_MAPPER;

    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void mapPreviews$registerExplorerMapProperty(CallbackInfo ci) {
        ID_MAPPER.put(
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "explorer_map_type"),
                ExplorerMapTypeProperty.TYPE
        );
    }
}