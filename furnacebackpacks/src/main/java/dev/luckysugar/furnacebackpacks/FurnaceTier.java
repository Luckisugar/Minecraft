package dev.luckysugar.furnacebackpacks;

import ironfurnaces.Config;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.Nullable;
import java.util.Locale;
import java.util.function.IntSupplier;

public enum FurnaceTier {
	COPPER("copper", Config.copperFurnaceSpeed::get, () -> 1),
	IRON("iron", Config.ironFurnaceSpeed::get, () -> 1),
	SILVER("silver", Config.silverFurnaceSpeed::get, () -> 1),
	GOLD("gold", Config.goldFurnaceSpeed::get, () -> 1),
	DIAMOND("diamond", Config.diamondFurnaceSpeed::get, () -> 1),
	EMERALD("emerald", Config.emeraldFurnaceSpeed::get, () -> 1),
	CRYSTAL("crystal", Config.crystalFurnaceSpeed::get, () -> 1),
	OBSIDIAN("obsidian", Config.obsidianFurnaceSpeed::get, () -> 1),
	NETHERITE("netherite", Config.netheriteFurnaceSpeed::get, () -> 1),
	ALLTHEMODIUM("allthemodium", Config.allthemodiumFurnaceSpeed::get, Config.allthemodiumFurnaceSmeltMult::get),
	VIBRANIUM("vibranium", Config.vibraniumFurnaceSpeed::get, Config.vibraniumFurnaceSmeltMult::get),
	UNOBTAINIUM("unobtainium", Config.unobtainiumFurnaceSpeed::get, Config.unobtainiumFurnaceSmeltMult::get);

	public static final String TIER_TAG = "sif_tier";
	public static final int VANILLA_COOK_TICKS = 200;

	private final String id;
	private final IntSupplier cookTicks;
	private final IntSupplier batchSize;

	FurnaceTier(String id, IntSupplier cookTicks, IntSupplier batchSize) {
		this.id = id;
		this.cookTicks = cookTicks;
		this.batchSize = batchSize;
	}

	public String id() {
		return id;
	}

	public int cookTicks() {
		return Math.max(1, cookTicks.getAsInt());
	}

	public int batch() {
		return Math.max(1, batchSize.getAsInt());
	}

	public double speedMultiplier() {
		return VANILLA_COOK_TICKS / (double) cookTicks();
	}

	public static @Nullable FurnaceTier from(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return null;
		}
		CompoundTag tag = data.copyTag();
		if (!tag.contains(TIER_TAG)) {
			return null;
		}
		String id = tag.getString(TIER_TAG);
		for (FurnaceTier tier : values()) {
			if (tier.id.equals(id)) {
				return tier;
			}
		}
		FurnaceBackpacks.LOGGER.warn("Auto-smelting upgrade has unknown tier '{}'", id.toLowerCase(Locale.ROOT));
		return null;
	}
}
