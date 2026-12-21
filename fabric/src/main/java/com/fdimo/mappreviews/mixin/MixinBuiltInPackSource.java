package com.fdimo.mappreviews.mixin;

import com.fdimo.mappreviews.Constants;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Consumer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BuiltInPackSource.class)
public abstract class MixinBuiltInPackSource {

    @Shadow
    @Final
    private PackType packType;

    @Inject(method = "loadPacks", at = @At("TAIL"))
    private void mapPreviews$registerModResourcePack(Consumer<Pack> onLoad, CallbackInfo ci) {
        if (this.packType != PackType.CLIENT_RESOURCES) {
            return;
        }
        FabricLoader loader = FabricLoader.getInstance();
        if (loader.isModLoaded("fabric-resource-loader-v0") || loader.isModLoaded("fabric-resource-loader-v1")) {
            return;
        }
        Optional<ModContainer> container = loader.getModContainer(Constants.MOD_ID);
        if (container.isEmpty()) {
            return;
        }
        for (Path root : container.get().getRootPaths()) {
            if (Files.isDirectory(root.resolve("assets"))) {
                Pack.Info info = new Pack.Info(Component.literal(Constants.MOD_NAME), 15, FeatureFlagSet.of());
                Pack pack = Pack.create(
                        Constants.MOD_ID,
                        Component.literal(Constants.MOD_NAME),
                        true,
                        id -> new PathPackResources(id, root, true),
                        info,
                        PackType.CLIENT_RESOURCES,
                        Pack.Position.BOTTOM,
                        true,
                        PackSource.BUILT_IN
                );
                if (pack != null) {
                    onLoad.accept(pack);
                }
                return;
            }
        }
    }
}