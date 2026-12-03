package dev.luckysugar.stockterminal;

import com.mojang.logging.LogUtils;

import com.mojang.serialization.Codec;

import dev.luckysugar.stockterminal.network.OpenParcelPayload;
import dev.luckysugar.stockterminal.network.OpenTerminalPayload;
import dev.luckysugar.stockterminal.network.OrderPayload;
import dev.luckysugar.stockterminal.network.ParcelAddressEditPayload;
import dev.luckysugar.stockterminal.network.ParcelAddressPayload;
import dev.luckysugar.stockterminal.network.ParcelPressPayload;
import dev.luckysugar.stockterminal.network.OrderResultPayload;
import dev.luckysugar.stockterminal.network.SnapshotPayload;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(StockTerminalMod.MOD_ID)
public class StockTerminalMod {
	public static final String MOD_ID = "stockterminal";
	public static final Logger LOGGER = LogUtils.getLogger();

	public static final DeferredRegister.DataComponents COMPONENTS =
		DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MOD_ID);
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<TerminalLink>> LINK =
		COMPONENTS.registerComponentType("link", builder -> builder
			.persistent(TerminalLink.CODEC)
			.networkSynchronized(TerminalLink.STREAM_CODEC));
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> ADDRESS =
		COMPONENTS.registerComponentType("address", builder -> builder
			.persistent(Codec.STRING)
			.networkSynchronized(ByteBufCodecs.STRING_UTF8));

	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
	public static final DeferredItem<StockTerminalItem> STOCK_TERMINAL = ITEMS.register("stock_terminal",
		() -> new StockTerminalItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
	public static final DeferredItem<ParcelPressItem> PARCEL_PRESS = ITEMS.register("parcel_press",
		() -> new ParcelPressItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

	public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
		DeferredRegister.create(Registries.RECIPE_SERIALIZER, MOD_ID);
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ResetTerminalRecipe>> RESET_RECIPE =
		RECIPE_SERIALIZERS.register("reset", () -> new net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<>(ResetTerminalRecipe::new));

	public static final DeferredRegister<CreativeModeTab> TABS =
		DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main",
		() -> CreativeModeTab.builder()
			.title(Component.translatable("itemGroup.stockterminal"))
			.icon(() -> new ItemStack(STOCK_TERMINAL.get()))
			.displayItems((params, output) -> {
				output.accept(STOCK_TERMINAL.get());
				output.accept(PARCEL_PRESS.get());
			})
			.build());

	public StockTerminalMod(IEventBus modBus) {
		COMPONENTS.register(modBus);
		ITEMS.register(modBus);
		ParcelPressMenu.TYPE.getId();
		StockTerminalMenu.MENUS.register(modBus);
		RECIPE_SERIALIZERS.register(modBus);
		TABS.register(modBus);
		modBus.addListener(StockTerminalMod::registerPayloads);
		NeoForge.EVENT_BUS.addListener(StockTerminalEvents::onRightClickBlock);
		if (FMLEnvironment.dist.isClient()) {
			modBus.addListener(dev.luckysugar.stockterminal.client.StockTerminalClient::onRegisterScreens);
			modBus.addListener(dev.luckysugar.stockterminal.client.StockTerminalClient::onRegisterKeys);
			NeoForge.EVENT_BUS.addListener(dev.luckysugar.stockterminal.client.StockTerminalClient::onClientTick);
			NeoForge.EVENT_BUS.addListener(dev.luckysugar.stockterminal.client.StockTerminalClient::onTooltip);
		}
		LOGGER.info("Stock Terminal ready. Pull only, both sides need the jar.");
	}

	private static void registerPayloads(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar("5");
		registrar.playToClient(SnapshotPayload.TYPE, SnapshotPayload.STREAM_CODEC, SnapshotPayload::handle);
		registrar.playToClient(OrderResultPayload.TYPE, OrderResultPayload.STREAM_CODEC, OrderResultPayload::handle);
		registrar.playToClient(ParcelAddressPayload.TYPE, ParcelAddressPayload.STREAM_CODEC, ParcelAddressPayload::handle);
		registrar.playToServer(OrderPayload.TYPE, OrderPayload.STREAM_CODEC, OrderPayload::handle);
		registrar.playToServer(OpenTerminalPayload.TYPE, OpenTerminalPayload.STREAM_CODEC, OpenTerminalPayload::handle);
		registrar.playToServer(OpenParcelPayload.TYPE, OpenParcelPayload.STREAM_CODEC, OpenParcelPayload::handle);
		registrar.playToServer(ParcelPressPayload.TYPE, ParcelPressPayload.STREAM_CODEC, ParcelPressPayload::handle);
		registrar.playToServer(ParcelAddressEditPayload.TYPE, ParcelAddressEditPayload.STREAM_CODEC, ParcelAddressEditPayload::handle);
	}
}
