package com.fdimo.mappreviews.mixin;

import com.fdimo.mappreviews.Constants;
import com.fdimo.mappreviews.client.MapPreviewSpecialRenderer;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpecialModelRenderers.class)
public abstract class MixinSpecialModelRenderers {

    @Shadow
    @Final
    private static ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> ID_MAPPER;

    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void mapPreviews$registerMapPreviewRenderer(CallbackInfo ci) {
        ID_MAPPER.put(
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "map_preview"),
                MapPreviewSpecialRenderer.Unbaked.MAP_CODEC
        );
    }
}
