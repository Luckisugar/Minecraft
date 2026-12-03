package dev.luckysugar.stockterminal;

import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class StockTerminalEvents {
	private StockTerminalEvents() {}

	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		ItemStack stack = event.getItemStack();
		if (!(stack.getItem() instanceof StockTerminalItem))
			return;
		LogisticallyLinkedBehaviour link = BlockEntityBehaviour.get(event.getLevel(), event.getPos(), LogisticallyLinkedBehaviour.TYPE);
		if (link == null)
			return;

		Player player = event.getEntity();
		if (player.isShiftKeyDown())
			return;
		event.setCanceled(true);
		if (!link.mayInteract(player)) {
			event.setCancellationResult(InteractionResult.FAIL);
			if (!event.getLevel().isClientSide)
				link.mayInteractMessage(player);
			return;
		}

		event.setCancellationResult(InteractionResult.SUCCESS);
		if (!event.getLevel().isClientSide)
			StockTerminalItem.bind(player, stack, new TerminalLink(link.freqId));
	}
}
