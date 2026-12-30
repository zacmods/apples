package com.zacmods.apples.item;

import java.util.List;
import java.util.function.Function;

import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

import com.zacmods.apples.Apples;

public final class ModItems {
	private ModItems() {
	}

	private static final int SECONDS = 20; // ticks
	private static final int MINUTES = 60 * SECONDS;

	// ---------------------------------------------------------------------------------------------
	// Food values
	// ---------------------------------------------------------------------------------------------

	/** Same nutrition as a plain apple, but edible with a full hunger bar. */
	private static final FoodProperties INFUSED_APPLE_FOOD = new FoodProperties.Builder()
			.nutrition(4)
			.saturationModifier(0.3F)
			.alwaysEdible()
			.build();

	/** Golden-apple food values, shared by every ore apple. */
	private static final FoodProperties ORE_APPLE_FOOD = new FoodProperties.Builder()
			.nutrition(4)
			.saturationModifier(1.2F)
			.alwaysEdible()
			.build();

	// ---------------------------------------------------------------------------------------------
	// Items
	// ---------------------------------------------------------------------------------------------

	/** Made from an apple and a potion. Its effects come from the potion_contents component. */
	public static final Item INFUSED_APPLE = register(
			"infused_apple",
			InfusedAppleItem::new,
			new Item.Properties()
					.food(INFUSED_APPLE_FOOD, Consumables.defaultFood().build())
					.component(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
	);

	/** Copper: cheap and conductive. A short work-speed boost. */
	public static final Item COPPER_APPLE = oreApple("copper_apple", Rarity.COMMON, effects(
			new MobEffectInstance(MobEffects.HASTE, 60 * SECONDS, 0),
			new MobEffectInstance(MobEffects.SPEED, 60 * SECONDS, 0)
	));

	/** Iron: sturdy. A little armor in apple form. */
	public static final Item IRON_APPLE = oreApple("iron_apple", Rarity.COMMON, effects(
			new MobEffectInstance(MobEffects.RESISTANCE, 90 * SECONDS, 0),
			new MobEffectInstance(MobEffects.ABSORPTION, 90 * SECONDS, 0)
	));

	/** Redstone: a quick, strong burst of energy. */
	public static final Item REDSTONE_APPLE = oreApple("redstone_apple", Rarity.COMMON, effects(
			new MobEffectInstance(MobEffects.SPEED, 30 * SECONDS, 1),
			new MobEffectInstance(MobEffects.HASTE, 30 * SECONDS, 1)
	));

	/** Lapis: the enchanter's apple. Gives experience and some luck. */
	public static final Item LAPIS_APPLE = register(
			"lapis_apple",
			properties -> new ExperienceAppleItem(properties, 7),
			new Item.Properties()
					.rarity(Rarity.UNCOMMON)
					.food(ORE_APPLE_FOOD, Consumables.defaultFood()
							.onConsume(effects(new MobEffectInstance(MobEffects.LUCK, 2 * MINUTES, 0)))
							.build())
	);

	/** Amethyst: clarity. Clears harmful effects (and only those) like a selective milk bucket. */
	public static final Item AMETHYST_APPLE = register(
			"amethyst_apple",
			Item::new,
			new Item.Properties()
					.rarity(Rarity.UNCOMMON)
					.food(ORE_APPLE_FOOD, Consumables.defaultFood()
							.onConsume(new RemoveStatusEffectsConsumeEffect(HolderSet.direct(
									MobEffects.POISON,
									MobEffects.WITHER,
									MobEffects.SLOWNESS,
									MobEffects.MINING_FATIGUE,
									MobEffects.WEAKNESS,
									MobEffects.BLINDNESS,
									MobEffects.DARKNESS,
									MobEffects.NAUSEA,
									MobEffects.HUNGER
							)))
							.onConsume(effects(new MobEffectInstance(MobEffects.NIGHT_VISION, 90 * SECONDS, 0)))
							.build())
	);

	/** Quartz: a clean hit of strength. */
	public static final Item QUARTZ_APPLE = oreApple("quartz_apple", Rarity.UNCOMMON, effects(
			new MobEffectInstance(MobEffects.STRENGTH, 90 * SECONDS, 0)
	));

	/** Echo shard: for the Deep Dark. Clears Darkness and Blindness and gives long Night Vision. */
	public static final Item ECHO_APPLE = register(
			"echo_apple",
			Item::new,
			new Item.Properties()
					.rarity(Rarity.RARE)
					.food(ORE_APPLE_FOOD, Consumables.defaultFood()
							.onConsume(new RemoveStatusEffectsConsumeEffect(HolderSet.direct(
									MobEffects.DARKNESS,
									MobEffects.BLINDNESS
							)))
							.onConsume(effects(new MobEffectInstance(MobEffects.NIGHT_VISION, 5 * MINUTES, 0)))
							.build())
	);

	/** Emerald: the trader's apple. Villagers love you for a while. */
	public static final Item EMERALD_APPLE = oreApple("emerald_apple", Rarity.UNCOMMON, effects(
			new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 5 * MINUTES, 0),
			new MobEffectInstance(MobEffects.LUCK, 5 * MINUTES, 0)
	));

	/** Diamond: a step between the golden apple and the enchanted golden apple. */
	public static final Item DIAMOND_APPLE = oreApple("diamond_apple", Rarity.RARE, effects(
			new MobEffectInstance(MobEffects.REGENERATION, 10 * SECONDS, 1),
			new MobEffectInstance(MobEffects.ABSORPTION, 2 * MINUTES, 1),
			new MobEffectInstance(MobEffects.RESISTANCE, 2 * MINUTES, 0)
	));

	/** Netherite: a craftable answer to the enchanted golden apple. Survives fire and lava. */
	public static final Item NETHERITE_APPLE = register(
			"netherite_apple",
			Item::new,
			new Item.Properties()
					.rarity(Rarity.EPIC)
					.fireResistant()
					.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
					.food(ORE_APPLE_FOOD, Consumables.defaultFood()
							.onConsume(effects(
									new MobEffectInstance(MobEffects.REGENERATION, 20 * SECONDS, 1),
									new MobEffectInstance(MobEffects.ABSORPTION, 2 * MINUTES, 3),
									new MobEffectInstance(MobEffects.RESISTANCE, 3 * MINUTES, 1),
									new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 5 * MINUTES, 0),
									new MobEffectInstance(MobEffects.STRENGTH, 3 * MINUTES, 0)
							))
							.build())
	);

	// ---------------------------------------------------------------------------------------------
	// Creative tab
	// ---------------------------------------------------------------------------------------------

	public static final ResourceKey<CreativeModeTab> CREATIVE_TAB_KEY =
			ResourceKey.create(Registries.CREATIVE_MODE_TAB, Apples.id("apples"));

	public static final CreativeModeTab CREATIVE_TAB = FabricCreativeModeTab.builder()
			.icon(() -> new ItemStack(DIAMOND_APPLE))
			.title(Component.translatable("itemGroup.apples"))
			.displayItems((parameters, output) -> {
				output.accept(COPPER_APPLE);
				output.accept(IRON_APPLE);
				output.accept(REDSTONE_APPLE);
				output.accept(LAPIS_APPLE);
				output.accept(AMETHYST_APPLE);
				output.accept(QUARTZ_APPLE);
				output.accept(ECHO_APPLE);
				output.accept(EMERALD_APPLE);
				output.accept(DIAMOND_APPLE);
				output.accept(NETHERITE_APPLE);

				// One infused apple for every potion that has effects, like the vanilla potion tab.
				parameters.holders().lookupOrThrow(Registries.POTION).listElements()
						.filter(potion -> potion.value().isEnabled(parameters.enabledFeatures()))
						.filter(potion -> !potion.value().getEffects().isEmpty())
						.forEach(potion -> {
							ItemStack apple = new ItemStack(INFUSED_APPLE);
							apple.set(DataComponents.POTION_CONTENTS, new PotionContents(potion));
							output.accept(apple);
						});
			})
			.build();

	// ---------------------------------------------------------------------------------------------
	// Helpers
	// ---------------------------------------------------------------------------------------------

	private static ApplyStatusEffectsConsumeEffect effects(MobEffectInstance... effects) {
		return new ApplyStatusEffectsConsumeEffect(List.of(effects));
	}

	private static Item oreApple(String name, Rarity rarity, ApplyStatusEffectsConsumeEffect effects) {
		Consumable consumable = Consumables.defaultFood().onConsume(effects).build();
		return register(name, Item::new, new Item.Properties().rarity(rarity).food(ORE_APPLE_FOOD, consumable));
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Apples.id(name));
		Item item = factory.apply(properties.setId(key));
		Registry.register(BuiltInRegistries.ITEM, key, item);
		return item;
	}

	public static void initialize() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CREATIVE_TAB_KEY, CREATIVE_TAB);
	}
}
