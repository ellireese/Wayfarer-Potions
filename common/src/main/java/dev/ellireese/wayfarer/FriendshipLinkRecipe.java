package dev.ellireese.wayfarer;

import com.mojang.serialization.MapCodec;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

final class FriendshipLinkRecipe extends CustomRecipe {
    static final RecipeSerializer<FriendshipLinkRecipe> SERIALIZER = new RecipeSerializer<>(
            MapCodec.unit(FriendshipLinkRecipe::new), StreamCodec.unit(new FriendshipLinkRecipe()));

    private record Ingredients(ItemStack bottle, FriendshipPotion.Target target) {}

    @Override
    public boolean matches(CraftingInput input, Level level) {
        // The client recipe preview uses the same ingredients. The server owns configuration.
        var ingredients = ingredients(input);
        var potion = WayfarerConfig.Potion.FRIENDSHIP;
        return ingredients != null && (level.isClientSide() || WayfarerConfig.enabled(potion)
                && (!(ingredients.bottle().getItem() instanceof FriendshipSplashPotion) || WayfarerConfig.get(potion).specialSplash()));
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        var ingredients = ingredients(input);
        if (ingredients == null) {
            return ItemStack.EMPTY;
        }
        var result = ingredients.bottle().copyWithCount(1);
        var data = new CompoundTag();
        data.putString("wayfarer_friend_name", ingredients.target().name());
        if (ingredients.target().uuid() != null) {
            data.putString("wayfarer_friend_uuid", ingredients.target().uuid().toString());
        }
        CustomData.set(DataComponents.CUSTOM_DATA, result, data);
        result.remove(DataComponents.CUSTOM_NAME);
        return result;
    }

    private Ingredients ingredients(CraftingInput input) {
        if (input.ingredientCount() != 2) {
            return null;
        }
        ItemStack bottle = null;
        FriendshipPotion.Target target = null;
        for (var stack : input.items()) {
            var item = stack.getItem();
            boolean linkable = item instanceof FriendshipPotion || item instanceof FriendshipSplashPotion;
            if (linkable && FriendshipPotion.Target.from(stack) == null) {
                bottle = stack;
            } else if (stack.is(Items.PLAYER_HEAD)) {
                target = headTarget(stack);
            }
        }
        return bottle == null || target == null ? null : new Ingredients(bottle, target);
    }

    private static FriendshipPotion.Target headTarget(ItemStack head) {
        var customName = head.get(DataComponents.CUSTOM_NAME);
        var profile = head.get(DataComponents.PROFILE);
        String name = customName != null ? customName.getString().trim()
                : profile == null ? "" : profile.name().orElse("");
        if (!name.matches("[A-Za-z0-9_]{1,16}")) {
            return null;
        }
        UUID uuid = customName == null && profile != null ? profile.partialProfile().id() : null;
        if (uuid != null && uuid.getMostSignificantBits() == 0 && uuid.getLeastSignificantBits() == 0) {
            uuid = null;
        }
        return new FriendshipPotion.Target(name, uuid);
    }

    @Override
    public RecipeSerializer<FriendshipLinkRecipe> getSerializer() {
        return SERIALIZER;
    }
}
