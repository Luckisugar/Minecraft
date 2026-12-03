package dev.luckysugar.furnacebackpacks;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;

import java.util.List;

public final class FurnaceItems {
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FurnaceBackpacks.MOD_ID);
	public static final DeferredRegister<CreativeModeTab> TABS =
		DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FurnaceBackpacks.MOD_ID);

	public static final DeferredItem<TieredAutoSmeltingItem> COPPER = item(FurnaceTier.COPPER);
	public static final DeferredItem<TieredAutoSmeltingItem> IRON = item(FurnaceTier.IRON);
	public static final DeferredItem<TieredAutoSmeltingItem> SILVER = item(FurnaceTier.SILVER);
	public static final DeferredItem<TieredAutoSmeltingItem> GOLD = item(FurnaceTier.GOLD);
	public static final DeferredItem<TieredAutoSmeltingItem> DIAMOND = item(FurnaceTier.DIAMOND);
	public static final DeferredItem<TieredAutoSmeltingItem> EMERALD = item(FurnaceTier.EMERALD);
	public static final DeferredItem<TieredAutoSmeltingItem> CRYSTAL = item(FurnaceTier.CRYSTAL);
	public static final DeferredItem<TieredAutoSmeltingItem> OBSIDIAN = item(FurnaceTier.OBSIDIAN);
	public static final DeferredItem<TieredAutoSmeltingItem> NETHERITE = item(FurnaceTier.NETHERITE);
	public static final DeferredItem<TieredAutoSmeltingItem> ALLTHEMODIUM = item(FurnaceTier.ALLTHEMODIUM);
	public static final DeferredItem<TieredAutoSmeltingItem> VIBRANIUM = item(FurnaceTier.VIBRANIUM);
	public static final DeferredItem<TieredAutoSmeltingItem> UNOBTAINIUM = item(FurnaceTier.UNOBTAINIUM);

	public static final List<DeferredItem<TieredAutoSmeltingItem>> ALL = List.of(
		COPPER, IRON, SILVER, GOLD, DIAMOND, EMERALD, CRYSTAL, OBSIDIAN, NETHERITE, ALLTHEMODIUM, VIBRANIUM, UNOBTAINIUM);

	public static final DeferredItem<TieredSmeltingItem> SMELT_COPPER = smelting(FurnaceTier.COPPER);
	public static final DeferredItem<TieredSmeltingItem> SMELT_IRON = smelting(FurnaceTier.IRON);
	public static final DeferredItem<TieredSmeltingItem> SMELT_SILVER = smelting(FurnaceTier.SILVER);
	public static final DeferredItem<TieredSmeltingItem> SMELT_GOLD = smelting(FurnaceTier.GOLD);
	public static final DeferredItem<TieredSmeltingItem> SMELT_DIAMOND = smelting(FurnaceTier.DIAMOND);
	public static final DeferredItem<TieredSmeltingItem> SMELT_EMERALD = smelting(FurnaceTier.EMERALD);
	public static final DeferredItem<TieredSmeltingItem> SMELT_CRYSTAL = smelting(FurnaceTier.CRYSTAL);
	public static final DeferredItem<TieredSmeltingItem> SMELT_OBSIDIAN = smelting(FurnaceTier.OBSIDIAN);
	public static final DeferredItem<TieredSmeltingItem> SMELT_NETHERITE = smelting(FurnaceTier.NETHERITE);
	public static final DeferredItem<TieredSmeltingItem> SMELT_ALLTHEMODIUM = smelting(FurnaceTier.ALLTHEMODIUM);
	public static final DeferredItem<TieredSmeltingItem> SMELT_VIBRANIUM = smelting(FurnaceTier.VIBRANIUM);
	public static final DeferredItem<TieredSmeltingItem> SMELT_UNOBTAINIUM = smelting(FurnaceTier.UNOBTAINIUM);

	public static final List<DeferredItem<TieredSmeltingItem>> SMELTING = List.of(
		SMELT_COPPER, SMELT_IRON, SMELT_SILVER, SMELT_GOLD, SMELT_DIAMOND, SMELT_EMERALD, SMELT_CRYSTAL, SMELT_OBSIDIAN,
		SMELT_NETHERITE, SMELT_ALLTHEMODIUM, SMELT_VIBRANIUM, SMELT_UNOBTAINIUM);

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("upgrades", () -> CreativeModeTab.builder()
		.title(Component.translatable("itemGroup.furnacebackpacks"))
		.icon(() -> COPPER.get().getDefaultInstance())
		.displayItems((parameters, output) -> {
			SMELTING.forEach(item -> output.accept(item.get()));
			ALL.forEach(item -> output.accept(item.get()));
		})
		.build());

	private FurnaceItems() {
	}

	public static void register(IEventBus modBus) {
		ITEMS.register(modBus);
		TABS.register(modBus);
	}

	public static void registerUpgradeContainers() {
		for (DeferredItem<?> item : ALL) {
			UpgradeContainerRegistry.register(item.getId(), ModItems.AUTO_SMELTING_TYPE);
		}
		for (DeferredItem<?> item : SMELTING) {
			UpgradeContainerRegistry.register(item.getId(), ModItems.SMELTING_TYPE);
		}
		FurnaceBackpacks.LOGGER.info("Furnace upgrade screens registered for {} backpack upgrades.", ALL.size() + SMELTING.size());
	}

	private static DeferredItem<TieredAutoSmeltingItem> item(FurnaceTier tier) {
		return ITEMS.register("auto_smelting_" + tier.id(), () -> new TieredAutoSmeltingItem(tier));
	}

	private static DeferredItem<TieredSmeltingItem> smelting(FurnaceTier tier) {
		return ITEMS.register("smelting_" + tier.id(), () -> new TieredSmeltingItem(tier));
	}
}
