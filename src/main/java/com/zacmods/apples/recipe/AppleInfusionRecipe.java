package com.zacmods.apples.recipe;

import com.mojang.serialization.MapCodec;
import org.jetbrains.annotations.Nullable;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import com.zacmods.apples.item.ModItems;

/**
 * Shapeless: one apple + one drinkable potion (with at least one effect) = one infused apple,
 * and the potion's glass bottle stays in the crafting grid.
 */
public class AppleInfusionRecipe extends CustomRecipe {
	public static final AppleInfusionRecipe INSTANCE = new AppleInfusionRecipe();
	public static final MapCodec<AppleInfusionRecipe> CODEC = MapCodec.unit(INSTANCE);
	public static final StreamCodec<RegistryFriendlyByteBuf, AppleInfusionRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
	public static final RecipeSerializer<AppleInfusionRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

	@Override
	public boolean matches(CraftingInput input, Level level) {
		return findIngredients(input) != null;
	}

	@Override
	public ItemStack assemble(CraftingInput input) {
		Ingredients ingredients = findIngredients(input);

		if (ingredients == null) {
			return ItemStack.EMPTY;
		}

		ItemStack result = new ItemStack(ModItems.INFUSED_APPLE);
		result.set(DataComponents.POTION_CONTENTS, ingredients.potion().get(DataComponents.POTION_CONTENTS));

		Float durationScale = ingredients.potion().get(DataComponents.POTION_DURATION_SCALE);
		if (durationScale != null) {
			result.set(DataComponents.POTION_DURATION_SCALE, durationScale);
		}

		return result;
	}

	/** Leaves an empty glass bottle where the potion was. */
	@Override
	public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
		NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);

		for (int i = 0; i < input.size(); i++) {
			if (input.getItem(i).is(Items.POTION)) {
				remaining.set(i, new ItemStack(Items.GLASS_BOTTLE));
			}
		}

		return remaining;
	}

	private static @Nullable Ingredients findIngredients(CraftingInput input) {
		ItemStack apple = ItemStack.EMPTY;
		ItemStack potion = ItemStack.EMPTY;

		for (ItemStack stack : input.items()) {
			if (stack.isEmpty()) {
				continue;
			}

			if (stack.is(Items.APPLE) && apple.isEmpty()) {
				apple = stack;
			} else if (stack.is(Items.POTION) && potion.isEmpty() && hasEffects(stack)) {
				potion = stack;
			} else {
				return null; // anything else, or a second apple or potion, breaks the recipe
			}
		}

		return apple.isEmpty() || potion.isEmpty() ? null : new Ingredients(apple, potion);
	}

	/** Water bottles, awkward potions and other effect-free brews can't infuse an apple. */
	private static boolean hasEffects(ItemStack potion) {
		PotionContents contents = potion.get(DataComponents.POTION_CONTENTS);
		return contents != null && contents.getAllEffects().iterator().hasNext();
	}

	@Override
	public RecipeSerializer<? extends CustomRecipe> getSerializer() {
		return SERIALIZER;
	}

	private record Ingredients(ItemStack apple, ItemStack potion) {
	}
}
