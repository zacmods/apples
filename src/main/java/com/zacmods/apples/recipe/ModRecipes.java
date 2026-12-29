package com.zacmods.apples.recipe;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

import com.zacmods.apples.Apples;

public final class ModRecipes {
	private ModRecipes() {
	}

	public static void initialize() {
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Apples.id("apple_infusion"), AppleInfusionRecipe.SERIALIZER);
	}
}
