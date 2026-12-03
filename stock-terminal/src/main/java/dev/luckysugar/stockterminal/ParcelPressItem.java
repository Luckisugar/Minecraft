package dev.luckysugar.stockterminal;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ParcelPressItem extends Item {
	public static final int ADDRESS_LIMIT = 128;

	public ParcelPressItem(Properties properties) {
		super(properties);
	}

	public static String addressOf(ItemStack stack) {
		String value = stack.get(StockTerminalMod.ADDRESS.get());
		if (value == null)
			return "";
		String trimmed = value.trim();
		return trimmed.length() > ADDRESS_LIMIT ? trimmed.substring(0, ADDRESS_LIMIT) : trimmed;
	}

	public static void remember(ItemStack stack, String address) {
		if (stack.isEmpty() || !(stack.getItem() instanceof ParcelPressItem))
			return;
		String trimmed = address == null ? "" : address.trim();
		if (trimmed.length() > ADDRESS_LIMIT)
			trimmed = trimmed.substring(0, ADDRESS_LIMIT);
		if (trimmed.isEmpty())
			stack.remove(StockTerminalMod.ADDRESS.get());
		else
			stack.set(StockTerminalMod.ADDRESS.get(), trimmed);
	}

	public static void open(ServerPlayer serverPlayer, int slot, String curio, int index) {
		ItemStack stack = CurioStacks.resolve(serverPlayer, slot, curio, index);
		String address = addressOf(stack);
		String curioId = curio == null ? "" : curio;
		boolean editing = serverPlayer.isShiftKeyDown();
		serverPlayer.openMenu(new SimpleMenuProvider(
			(id, inventory, opener) -> new ParcelPressMenu(id, inventory, slot, curioId, index, address),
			Component.translatable(editing ? "gui.stockterminal.parcel_edit" : "gui.stockterminal.parcel")
		), buf -> {
			buf.writeVarInt(slot);
			buf.writeUtf(curioId);
			buf.writeVarInt(index);
			buf.writeUtf(address);
		});
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("item.stockterminal.parcel_press.use").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.translatable("item.stockterminal.parcel_press.edit").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.translatable("item.stockterminal.parcel_press.address").withStyle(ChatFormatting.GRAY));
		if (CurioStacks.loaded())
			tooltip.add(Component.translatable("item.stockterminal.curio").withStyle(ChatFormatting.GRAY));
		String address = addressOf(stack);
		if (!address.isEmpty())
			tooltip.add(Component.literal(address).withStyle(ChatFormatting.GOLD));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			int slot = hand == InteractionHand.MAIN_HAND ? serverPlayer.getInventory().selected : 40;
			open(serverPlayer, slot, "", 0);
		}
		return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
	}
}
