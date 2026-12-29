package com.zacmods.apples.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;

/**
 * An apple carrying a potion's effects in its {@code minecraft:potion_contents} component.
 *
 * <p>No custom eating code is needed: {@link PotionContents} is a vanilla consume listener, so when an
 * item that has it finishes being eaten, the game applies the potion's effects by itself. The same
 * component also draws the effect list in the tooltip and drives the item model's potion tint.
 */
public class InfusedAppleItem extends Item {
	public InfusedAppleItem(Properties properties) {
		super(properties);
	}

	/**
	 * Names the apple after its potion, the way vanilla names potions: "Apple of Swiftness",
	 * "Apple of Healing", and so on, from keys like {@code item.apples.infused_apple.effect.swiftness}.
	 * Potions added by other mods fall back to "Infused Apple" until a translation exists.
	 */
	@Override
	public Component getName(ItemStack stack) {
		PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);

		if (contents == null) {
			return super.getName(stack);
		}

		String potionName = contents.customName()
				.or(() -> contents.potion().map(holder -> holder.value().name()))
				.orElse("empty");

		return Component.translatableWithFallback(
				this.getDescriptionId() + ".effect." + potionName,
				"Infused Apple"
		);
	}
}
