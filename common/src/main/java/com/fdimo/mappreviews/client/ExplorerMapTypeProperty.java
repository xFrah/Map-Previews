package com.fdimo.mappreviews.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public record ExplorerMapTypeProperty() implements SelectItemModelProperty<String> {
    public static final Codec<String> VALUE_CODEC = Codec.STRING;
    public static final SelectItemModelProperty.Type<ExplorerMapTypeProperty, String> TYPE =
            SelectItemModelProperty.Type.create(MapCodec.unit(new ExplorerMapTypeProperty()), VALUE_CODEC);

    @Override
    public @Nullable String get(
            ItemStack itemStack,
            @Nullable ClientLevel level,
            @Nullable LivingEntity owner,
            int seed,
            ItemDisplayContext displayContext
    ) {
        return MapIconHelper.getExplorerMapModelName(itemStack);
    }

    @Override
    public SelectItemModelProperty.Type<ExplorerMapTypeProperty, String> type() {
        return TYPE;
    }

    @Override
    public Codec<String> valueCodec() {
        return VALUE_CODEC;
    }
}