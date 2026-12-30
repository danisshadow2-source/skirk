package dev.abyssaledge.data;

import com.mojang.serialization.Codec;
import dev.abyssaledge.registry.ModRegistry;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/** Неизменяемое значение 0..100. Меняется только на сервере через set/add. */
public record SerpentsSubtlety(int points) {
    public static final int MAX = 100;
    public static final Codec<SerpentsSubtlety> CODEC =
            Codec.intRange(0, MAX).xmap(SerpentsSubtlety::new, SerpentsSubtlety::points);

    public static int get(Player player) {
        return player.getData(ModRegistry.SUBTLETY.get()).points();
    }

    public static void set(Player player, int value) {
        player.setData(ModRegistry.SUBTLETY.get(), new SerpentsSubtlety(Mth.clamp(value, 0, MAX)));
    }

    public static void add(Player player, int delta) {
        set(player, get(player) + delta);
    }
}
