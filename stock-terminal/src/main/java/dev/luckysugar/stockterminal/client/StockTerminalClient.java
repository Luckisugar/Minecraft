package dev.luckysugar.stockterminal.client;

import java.util.List;

import org.lwjgl.glfw.GLFW;

import dev.luckysugar.stockterminal.CurioStacks;
import dev.luckysugar.stockterminal.ParcelPressItem;
import dev.luckysugar.stockterminal.StockLine;
import dev.luckysugar.stockterminal.StockTerminalItem;
import dev.luckysugar.stockterminal.StockTerminalMenu;
import dev.luckysugar.stockterminal.StockTerminalMod;
import dev.luckysugar.stockterminal.network.OpenParcelPayload;
import dev.luckysugar.stockterminal.network.OpenTerminalPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class StockTerminalClient {
	public static final KeyMapping OPEN = new KeyMapping(
		"key.stockterminal.open",
		KeyConflictContext.IN_GAME,
		com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,
		GLFW.GLFW_KEY_Y,
		"key.categories.stockterminal"
	);
	public static final KeyMapping PARCEL = new KeyMapping(
		"key.stockterminal.parcel",
		KeyConflictContext.IN_GAME,
		com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,
		GLFW.GLFW_KEY_U,
		"key.categories.stockterminal"
	);

	private StockTerminalClient() {}

	public static void onRegisterScreens(RegisterMenuScreensEvent event) {
		event.register(StockTerminalMenu.TYPE.get(), StockTerminalScreen::new);
		event.register(dev.luckysugar.stockterminal.ParcelPressMenu.TYPE.get(), ParcelPressScreen::new);
	}

	public static void parcelAddress(String address) {
		if (Minecraft.getInstance().screen instanceof ParcelPressScreen screen)
			screen.setAddress(address);
	}

	public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
		event.register(OPEN);
		event.register(PARCEL);
	}

	public static void onClientTick(ClientTickEvent.Post event) {
		Minecraft minecraft = Minecraft.getInstance();
		while (OPEN.consumeClick()) {
			if (minecraft.player == null || minecraft.screen != null)
				continue;
			openTerminal(minecraft.player);
		}
		while (PARCEL.consumeClick()) {
			if (minecraft.player == null || minecraft.screen != null)
				continue;
			openParcel(minecraft.player);
		}
	}

	public static void onTooltip(ItemTooltipEvent event) {
		ItemStack stack = event.getItemStack();
		if (stack.is(StockTerminalMod.STOCK_TERMINAL.get())) {
			MutableComponent key = OPEN.isUnbound()
				? Component.translatable("item.stockterminal.stock_terminal.key_unbound")
				: Component.translatable("item.stockterminal.stock_terminal.key", OPEN.getTranslatedKeyMessage());
			event.getToolTip().add(key.withStyle(ChatFormatting.GRAY));
		} else if (stack.is(StockTerminalMod.PARCEL_PRESS.get())) {
			MutableComponent key = PARCEL.isUnbound()
				? Component.translatable("item.stockterminal.parcel_press.key_unbound")
				: Component.translatable("item.stockterminal.parcel_press.key", PARCEL.getTranslatedKeyMessage());
			event.getToolTip().add(key.withStyle(ChatFormatting.GRAY));
		}
	}

	private static void openTerminal(Player player) {
		int unlinked = -1;
		for (int n = 0; n < 37; n++) {
			int slot = n < 36 ? n : 40;
			ItemStack stack = player.getInventory().getItem(slot);
			if (!(stack.getItem() instanceof StockTerminalItem))
				continue;
			if (StockTerminalItem.linkOf(stack) != null) {
				PacketDistributor.sendToServer(new OpenTerminalPayload(slot, "", 0));
				return;
			}
			if (unlinked < 0)
				unlinked = slot;
		}
		var linkedCurio = CurioStacks.find(player, stack ->
			stack.getItem() instanceof StockTerminalItem && StockTerminalItem.linkOf(stack) != null);
		if (linkedCurio.isPresent()) {
			CurioStacks.Ref ref = linkedCurio.get();
			PacketDistributor.sendToServer(new OpenTerminalPayload(-1, ref.id(), ref.index()));
			return;
		}
		if (unlinked >= 0) {
			PacketDistributor.sendToServer(new OpenTerminalPayload(unlinked, "", 0));
			return;
		}
		CurioStacks.find(player, stack -> stack.getItem() instanceof StockTerminalItem).ifPresent(ref ->
			PacketDistributor.sendToServer(new OpenTerminalPayload(-1, ref.id(), ref.index())));
	}

	private static void openParcel(Player player) {
		for (int n = 0; n < 37; n++) {
			int slot = n < 36 ? n : 40;
			if (player.getInventory().getItem(slot).getItem() instanceof ParcelPressItem) {
				PacketDistributor.sendToServer(new OpenParcelPayload(slot, "", 0));
				return;
			}
		}
		CurioStacks.find(player, stack -> stack.getItem() instanceof ParcelPressItem).ifPresent(ref ->
			PacketDistributor.sendToServer(new OpenParcelPayload(-1, ref.id(), ref.index())));
	}

	public static void accept(List<StockLine> lines) {
		if (Minecraft.getInstance().screen instanceof StockTerminalScreen screen)
			screen.accept(lines);
	}

	public static void apply(int token, boolean sent, List<StockLine> taken) {
		if (Minecraft.getInstance().screen instanceof StockTerminalScreen screen)
			screen.apply(token, sent, taken);
	}
}
