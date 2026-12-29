package com.zacmods.apples;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;

import com.zacmods.apples.item.ModItems;
import com.zacmods.apples.recipe.ModRecipes;

public class Apples implements ModInitializer {
	public static final String MOD_ID = "apples";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModItems.initialize();
		ModRecipes.initialize();
	}
}
