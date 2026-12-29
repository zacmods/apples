package com.zacmods.apples.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * An apple that also gives experience points when eaten (used by the lapis apple).
 */
public class ExperienceAppleItem extends Item {
	private final int experience;

	public ExperienceAppleItem(Properties properties, int experience) {
		super(properties);
		this.experience = experience;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (!level.isClientSide() && entity instanceof Player player) {
			player.giveExperiencePoints(this.experience);
		}

		return super.finishUsingItem(stack, level, entity);
	}
}
