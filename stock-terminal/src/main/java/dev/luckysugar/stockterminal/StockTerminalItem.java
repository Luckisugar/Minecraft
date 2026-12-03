package dev.luckysugar.stockterminal;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;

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

public class StockTerminalItem extends Item {
	public StockTerminalItem(Properties properties) {
		super(properties);
	}

	public static @Nullable TerminalLink linkOf(ItemStack stack) {
		return stack.get(StockTerminalMod.LINK.get());
	}

	public static void bind(Player player, ItemStack stack, TerminalLink link) {
		stack.set(StockTerminalMod.LINK.get(), link);
		player.displayClientMessage(Component.translatable("message.stockterminal.linked"), true);
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return linkOf(stack) != null;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		TerminalLink link = linkOf(stack);
		tooltip.add(Component.translatable(link == null
			? "item.stockterminal.stock_terminal.unlinked"
			: "item.stockterminal.stock_terminal.linked").withStyle(ChatFormatting.GOLD));
		tooltip.add(Component.translatable("item.stockterminal.stock_terminal.use").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.translatable("item.stockterminal.stock_terminal.pull").withStyle(ChatFormatting.GRAY));
		if (CurioStacks.loaded())
			tooltip.add(Component.translatable("item.stockterminal.curio").withStyle(ChatFormatting.GRAY));
	}

	public static void open(ServerPlayer player, ItemStack stack) {
		TerminalLink link = linkOf(stack);
		if (link == null) {
			player.displayClientMessage(Component.translatable("message.stockterminal.not_linked"), true);
			return;
		}
		var links = LogisticallyLinkedBehaviour.getAllPresent(link.frequency(), false);
		if (!links.isEmpty() && !links.iterator().next().mayInteractMessage(player))
			return;
		player.openMenu(new SimpleMenuProvider(
			(id, inventory, opener) -> new StockTerminalMenu(id, inventory, link.frequency()),
			Component.translatable("gui.stockterminal.title")
		), buf -> buf.writeUUID(link.frequency()));
		if (player.containerMenu instanceof StockTerminalMenu menu)
			menu.pushNow(player);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.isShiftKeyDown())
			return InteractionResultHolder.pass(stack);
		if (linkOf(stack) == null) {
			if (!level.isClientSide)
				player.displayClientMessage(Component.translatable("message.stockterminal.not_linked"), true);
			return InteractionResultHolder.fail(stack);
		}
		if (player instanceof ServerPlayer serverPlayer)
			open(serverPlayer, stack);
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}
}
