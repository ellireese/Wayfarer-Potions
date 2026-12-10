package dev.ellireese.wayfarer;

import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class WayfarerAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Wayfarer.MOD_ID);
    private static final Supplier<AttachmentType<GlobalPos>> LAST_DEATH = ATTACHMENTS.register(
            "last_death", () -> AttachmentType.builder(() -> (GlobalPos) null).serialize(GlobalPos.CODEC.fieldOf("position")).copyOnDeath().build());
    private static final Supplier<AttachmentType<GlobalPos>> LAST_BED = ATTACHMENTS.register(
            "last_bed", () -> AttachmentType.builder(() -> (GlobalPos) null).serialize(GlobalPos.CODEC.fieldOf("position")).copyOnDeath().build());
    private static final Supplier<AttachmentType<Long>> NEXT_USE = ATTACHMENTS.register(
            "wanderlust_next_use", () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG.fieldOf("deadline")).copyOnDeath().build());

    private WayfarerAttachments() {}

    public static void register(IEventBus bus) {
        ATTACHMENTS.register(bus);
    }

    public static GlobalPos get(ServerPlayer player, Waypoint waypoint) {
        return player.getExistingDataOrNull(type(waypoint));
    }

    public static void set(ServerPlayer player, Waypoint waypoint, GlobalPos position) {
        player.setData(type(waypoint), position);
    }

    public static Long getNextUse(ServerPlayer player) {
        return player.getExistingDataOrNull(NEXT_USE);
    }

    public static void setNextUse(ServerPlayer player, long deadline) {
        player.setData(NEXT_USE, deadline);
    }

    public static boolean hasFtbEssentials() {
        return ModList.get().isLoaded("ftbessentials");
    }

    private static Supplier<AttachmentType<GlobalPos>> type(Waypoint waypoint) {
        return waypoint == Waypoint.LAST_DEATH ? LAST_DEATH : LAST_BED;
    }
}
