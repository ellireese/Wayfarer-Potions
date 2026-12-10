package dev.ellireese.wayfarer;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.GlobalPos;

public final class WayfarerAttachments {
   private static final Codec<GlobalPos> WAYPOINT_CODEC = GlobalPos.CODEC;
   private static final AttachmentType<GlobalPos> LAST_DEATH = AttachmentRegistry.create(
      Wayfarer.id("last_death"), var0 -> var0.persistent(WAYPOINT_CODEC).copyOnDeath()
   );
   private static final AttachmentType<GlobalPos> LAST_BED = AttachmentRegistry.create(
      Wayfarer.id("last_bed"), var0 -> var0.persistent(WAYPOINT_CODEC).copyOnDeath()
   );

   private static final AttachmentType<Long> NEXT_USE = AttachmentRegistry.create(
      Wayfarer.id("wanderlust_next_use"), builder -> builder.persistent(Codec.LONG).copyOnDeath());

   public static GlobalPos get(ServerPlayer player, Waypoint waypoint) {
      return ((AttachmentTarget) player).getAttached(type(waypoint));
   }

   public static void set(ServerPlayer player, Waypoint waypoint, GlobalPos position) {
      ((AttachmentTarget) player).setAttached(type(waypoint), position);
   }

   public static Long getNextUse(ServerPlayer player) {
      return ((AttachmentTarget) player).getAttached(NEXT_USE);
   }

   public static void setNextUse(ServerPlayer player, long deadline) {
      ((AttachmentTarget) player).setAttached(NEXT_USE, deadline);
   }

   public static boolean hasFtbEssentials() {
      return FabricLoader.getInstance().isModLoaded("ftbessentials");
   }

   private static AttachmentType<GlobalPos> type(Waypoint waypoint) {
      return waypoint == Waypoint.LAST_DEATH ? LAST_DEATH : LAST_BED;
   }

   private WayfarerAttachments() {
   }

   public static void init() {
   }
}
