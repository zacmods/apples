package com.zacmods.apples.test;

import java.util.List;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingInput;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.zacmods.apples.item.ModItems;
import com.zacmods.apples.recipe.AppleInfusionRecipe;

public class ApplesGameTest {
	private static ItemStack potion(net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion> type) {
		ItemStack stack = new ItemStack(Items.POTION);
		stack.set(DataComponents.POTION_CONTENTS, new PotionContents(type));
		return stack;
	}

	private static void check(boolean condition, GameTestHelper helper, String message) {
		if (!condition) {
			throw new GameTestAssertException(Component.literal(message), (int) helper.getTick());
		}
	}

	@GameTest
	public void appleAndPotionMakeInfusedApple(GameTestHelper helper) {
		CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(Items.APPLE), potion(Potions.SWIFTNESS)));
		AppleInfusionRecipe recipe = AppleInfusionRecipe.INSTANCE;

		check(recipe.matches(input, helper.getLevel()), helper, "apple + swiftness potion should match");

		ItemStack result = recipe.assemble(input);
		check(result.is(ModItems.INFUSED_APPLE), helper, "result should be an infused apple");
		PotionContents contents = result.get(DataComponents.POTION_CONTENTS);
		check(contents != null && contents.is(Potions.SWIFTNESS), helper, "result should carry the swiftness potion");
		check(result.getMaxStackSize() == 64, helper, "infused apples should stack to 64");

		FoodProperties food = result.get(DataComponents.FOOD);
		check(food != null && food.canAlwaysEat(), helper, "infused apples should be edible when full");

		NonNullList<ItemStack> remaining = recipe.getRemainingItems(input);
		check(remaining.get(0).isEmpty(), helper, "the apple should be used up");
		check(remaining.get(1).is(Items.GLASS_BOTTLE), helper, "the potion should leave a glass bottle");

		helper.succeed();
	}

	@GameTest
	public void effectFreePotionsAndExtrasDoNotMatch(GameTestHelper helper) {
		AppleInfusionRecipe recipe = AppleInfusionRecipe.INSTANCE;

		CraftingInput water = CraftingInput.of(2, 1, List.of(new ItemStack(Items.APPLE), potion(Potions.WATER)));
		check(!recipe.matches(water, helper.getLevel()), helper, "a water bottle should not infuse an apple");

		CraftingInput twoApples = CraftingInput.of(3, 1, List.of(new ItemStack(Items.APPLE), new ItemStack(Items.APPLE), potion(Potions.SWIFTNESS)));
		check(!recipe.matches(twoApples, helper.getLevel()), helper, "two apples with one potion should not match");

		CraftingInput splash = CraftingInput.of(2, 1, List.of(new ItemStack(Items.APPLE), new ItemStack(Items.SPLASH_POTION)));
		check(!recipe.matches(splash, helper.getLevel()), helper, "splash potions should not match");

		helper.succeed();
	}

	@GameTest
	public void eatingInfusedAppleAppliesPotion(GameTestHelper helper) {
		LivingEntity zombie = helper.spawnMob(EntityTypes.ZOMBIE, 1, 1, 1).withNoFreeWill().spawn();
		CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(Items.APPLE), potion(Potions.SWIFTNESS)));
		ItemStack apple = AppleInfusionRecipe.INSTANCE.assemble(input);

		apple.finishUsingItem(helper.getLevel(), zombie);

		check(zombie.hasEffect(MobEffects.SPEED), helper, "eating an apple of swiftness should give Speed");
		helper.succeed();
	}

	@GameTest
	public void eatingNetheriteAppleAppliesEffects(GameTestHelper helper) {
		LivingEntity zombie = helper.spawnMob(EntityTypes.ZOMBIE, 1, 1, 1).withNoFreeWill().spawn();

		new ItemStack(ModItems.NETHERITE_APPLE).finishUsingItem(helper.getLevel(), zombie);

		check(zombie.hasEffect(MobEffects.FIRE_RESISTANCE), helper, "netherite apple should give Fire Resistance");
		check(zombie.hasEffect(MobEffects.ABSORPTION), helper, "netherite apple should give Absorption");
		helper.succeed();
	}

	@GameTest
	public void amethystAppleClearsHarmfulEffects(GameTestHelper helper) {
		LivingEntity zombie = helper.spawnMob(EntityTypes.ZOMBIE, 1, 1, 1).withNoFreeWill().spawn();
		zombie.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.WEAKNESS, 600));
		zombie.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.STRENGTH, 600));

		new ItemStack(ModItems.AMETHYST_APPLE).finishUsingItem(helper.getLevel(), zombie);

		check(!zombie.hasEffect(MobEffects.WEAKNESS), helper, "amethyst apple should remove Weakness");
		check(zombie.hasEffect(MobEffects.STRENGTH), helper, "amethyst apple should keep Strength");
		check(zombie.hasEffect(MobEffects.NIGHT_VISION), helper, "amethyst apple should give Night Vision");
		helper.succeed();
	}

	@GameTest
	public void quartzAndEchoApplesWork(GameTestHelper helper) {
		LivingEntity zombie = helper.spawnMob(EntityTypes.ZOMBIE, 1, 1, 1).withNoFreeWill().spawn();
		zombie.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.DARKNESS, 600));

		new ItemStack(ModItems.QUARTZ_APPLE).finishUsingItem(helper.getLevel(), zombie);
		new ItemStack(ModItems.ECHO_APPLE).finishUsingItem(helper.getLevel(), zombie);

		check(zombie.hasEffect(MobEffects.STRENGTH), helper, "quartz apple should give Strength");
		check(!zombie.hasEffect(MobEffects.DARKNESS), helper, "echo apple should remove Darkness");
		check(zombie.hasEffect(MobEffects.NIGHT_VISION), helper, "echo apple should give Night Vision");
		helper.succeed();
	}
}
