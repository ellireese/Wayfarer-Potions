package dev.ellireese.wayfarer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

final class FriendshipBlocks extends SavedData {
    private static final long BLOCK_MILLIS = Duration.ofMinutes(30).toMillis();

    private record Pair(UUID recipient, UUID sender) {}

    private record Entry(UUID recipient, UUID sender, long until) {
        private static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("recipient").forGetter(Entry::recipient),
                UUIDUtil.CODEC.fieldOf("sender").forGetter(Entry::sender),
                Codec.LONG.fieldOf("until").forGetter(Entry::until)
        ).apply(instance, Entry::new));
    }

    private static final SavedDataType<FriendshipBlocks> TYPE = new SavedDataType<>(
            Wayfarer.id("friendship_blocks"), FriendshipBlocks::new,
            Entry.CODEC.listOf().fieldOf("blocks").codec().xmap(FriendshipBlocks::new, FriendshipBlocks::entries),
            DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    private final Map<Pair, Long> blockedUntil = new HashMap<>();

    private FriendshipBlocks() {}

    private FriendshipBlocks(List<Entry> entries) {
        long now = System.currentTimeMillis();
        for (var entry : entries) {
            if (entry.until() > now) {
                blockedUntil.put(new Pair(entry.recipient(), entry.sender()), entry.until());
            }
        }
    }

    static FriendshipBlocks in(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    boolean blocks(UUID recipient, UUID sender) {
        var pair = new Pair(recipient, sender);
        var until = blockedUntil.get(pair);
        if (until == null) {
            return false;
        }
        if (until > System.currentTimeMillis()) {
            return true;
        }
        blockedUntil.remove(pair);
        setDirty();
        return false;
    }

    void block(UUID recipient, UUID sender) {
        long now = System.currentTimeMillis();
        blockedUntil.values().removeIf(until -> until <= now);
        blockedUntil.put(new Pair(recipient, sender), now + BLOCK_MILLIS);
        setDirty();
    }

    private List<Entry> entries() {
        long now = System.currentTimeMillis();
        return blockedUntil.entrySet().stream().filter(entry -> entry.getValue() > now)
                .map(entry -> new Entry(entry.getKey().recipient(), entry.getKey().sender(), entry.getValue()))
                .toList();
    }
}
