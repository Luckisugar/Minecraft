package dev.luckysugar.furnacebackpacks;

import ironfurnaces.Config;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.Nullable;
import java.util.Locale;
import java.util.function.IntSupplier;

public enum FurnaceTier {
	COPPER("copper", Config.copperFurnaceSpeed::get, () -> 1, false),
	IRON("iron", Config.ironFurnaceSpeed::get, () -> 1, false),
	SILVER("silver", Config.silverFurnaceSpeed::get, () -> 1, false),
	GOLD("gold", Config.goldFurnaceSpeed::get, () -> 1, false),
	DIAMOND("diamond", Config.diamondFurnaceSpeed::get, () -> 1, false),
	EMERALD("emerald", Config.emeraldFurnaceSpeed::get, () -> 1, false),
	CRYSTAL("crystal", Config.crystalFurnaceSpeed::get, () -> 1, false),
	OBSIDIAN("obsidian", Config.obsidianFurnaceSpeed::get, () -> 1, false),
	NETHERITE("netherite", Config.netheriteFurnaceSpeed::get, () -> 1, false),
	ALLTHEMODIUM("allthemodium", Config.allthemodiumFurnaceSpeed::get, Config.allthemodiumFurnaceSmeltMult::get, true),
	VIBRANIUM("vibranium", Config.vibraniumFurnaceSpeed::get, Config.vibraniumFurnaceSmeltMult::get, true),
	UNOBTAINIUM("unobtainium", Config.unobtainiumFurnaceSpeed::get, Config.unobtainiumFurnaceSmeltMult::get, true);

	public static final String TIER_TAG = "sif_tier";
	public static final int VANILLA_COOK_TICKS = 200;
	/**
	 * Backpack upgrades cannot take an Iron Furnaces speed augment, so they cook
	 * faster than the placed furnace of the same tier. High tiers already batch.
	 */
	public static final double BACKPACK_SPEED = 1.5;

	private final String id;
	private final IntSupplier cookTicks;
	private final IntSupplier batchSize;
	private final boolean batches;

	FurnaceTier(String id, IntSupplier cookTicks, IntSupplier batchSize, boolean batches) {
		this.id = id;
		this.cookTicks = cookTicks;
		this.batchSize = batchSize;
		this.batches = batches;
	}

	public String id() {
		return id;
	}

	public int cookTicks() {
		try {
			return Math.max(1, cookTicks.getAsInt());
		} catch (RuntimeException ex) {
			FurnaceBackpacks.LOGGER.warn("Iron Furnaces speed was not ready for tier {}. Using vanilla cook time.", id);
			return VANILLA_COOK_TICKS;
		}
	}

	public int batch() {
		try {
			return Math.max(1, batchSize.getAsInt());
		} catch (RuntimeException ex) {
			FurnaceBackpacks.LOGGER.warn("Iron Furnaces batch size was not ready for tier {}. Cooking one item.", id);
			return 1;
		}
	}

	public boolean batches() {
		return batches;
	}

	public double speedMultiplier() {
		return BACKPACK_SPEED * VANILLA_COOK_TICKS / (double) cookTicks();
	}

	public static @Nullable FurnaceTier from(ItemStack stack) {
		ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
		if (FurnaceBackpacks.MOD_ID.equals(key.getNamespace())) {
			String path = key.getPath();
			String tierId = null;
			if (path.startsWith("auto_smelting_")) {
				tierId = path.substring("auto_smelting_".length());
			} else if (path.startsWith("smelting_")) {
				tierId = path.substring("smelting_".length());
			}
			if (tierId != null) {
				FurnaceTier registered = byId(tierId);
				if (registered != null) {
					return registered;
				}
			}
		}
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return null;
		}
		CompoundTag tag = data.copyTag();
		if (!tag.contains(TIER_TAG)) {
			return null;
		}
		return byId(tag.getString(TIER_TAG));
	}

	private static @Nullable FurnaceTier byId(String id) {
		for (FurnaceTier tier : values()) {
			if (tier.id.equals(id)) {
				return tier;
			}
		}
		FurnaceBackpacks.LOGGER.warn("Auto-smelting upgrade has unknown tier '{}'", id.toLowerCase(Locale.ROOT));
		return null;
	}
}
