package com.blebcraft.blebrftw.game;

import com.blebcraft.blebrftw.game.wool.WoolRule;
import com.google.common.base.Preconditions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.resources.ResourceKey;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public record GameOptions(@NotNull WoolRule woolRule) {
    public static final Codec<GameOptions> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    RftwRegistries.WOOL_RULE_REGISTRY.byNameCodec().fieldOf("WoolRule").forGetter(GameOptions::woolRule))
                    .apply(instance, GameOptions::new));
    
    @NotNull
    @Contract(value = "->new", pure = true)
    public static GameOptions createDefault() {
        return new Builder().build();
    }
    
    public static class Builder {
        private ResourceKey<WoolRule> woolRule;
        
        @NotNull
        @Contract("_ -> this")
        public Builder withWoolRule(ResourceKey<WoolRule> woolRule) {
            Preconditions.checkNotNull(woolRule);
            
            this.woolRule = woolRule;
            
            return this;
        }
        
        @NotNull
        @Contract(value = "->new", pure = true)
        public GameOptions build() {
            return new GameOptions(
                    getOrDefault(RftwRegistries.WOOL_RULE_REGISTRY, this.woolRule));
        }
        
        @NotNull
        @Contract(pure = true)
        private static <T> T getOrDefault(@NotNull DefaultedRegistry<T> registry, @Nullable ResourceKey<T> key) {
            if (key == null) {
                return registry.get(registry.getDefaultKey());
            } else {
                return registry.getOrThrow(key);
            }
        }
    }
}
