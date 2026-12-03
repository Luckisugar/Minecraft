package dev.luckysugar.stockterminal;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagerItemHandler;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public final class StockPull {
	private StockPull() {}

	public static List<StockLine> snapshot(ServerPlayer player, UUID frequency) {
		List<StockLine> lines = new ArrayList<>();
		Set<IItemHandler> seen = Collections.newSetFromMap(new IdentityHashMap<>());
		for (LogisticallyLinkedBehaviour link : present(frequency)) {
			if (!link.mayInteract(player))
				continue;
			if (!(link.blockEntity instanceof PackagerLinkBlockEntity packagerLink))
				continue;
			PackagerBlockEntity packager = packagerLink.getPackager();
			if (packager == null)
				continue;
			IItemHandler inventory = packager.targetInventory.getInventory();
			if (inventory == null || inventory instanceof PackagerItemHandler || !seen.add(inventory))
				continue;
			var summary = packager.getAvailableItems();
			for (BigItemStack entry : summary.getStacks()) {
				if (entry.stack.isEmpty() || entry.count == 0)
					continue;
				add(lines, entry.stack, entry.count);
			}
		}
		return lines;
	}

	public static List<StockLine> pullOrder(ServerPlayer player, UUID frequency, List<StockLine> requested) {
		List<StockLine> taken = new ArrayList<>();
		if (requested == null || requested.isEmpty())
			return taken;
		Collection<LogisticallyLinkedBehaviour> links = present(frequency);
		if (links.isEmpty()) {
			player.displayClientMessage(Component.translatable("message.stockterminal.missing"), true);
			return taken;
		}
		if (!links.iterator().next().mayInteractMessage(player))
			return taken;

		List<StockLine> stock = snapshot(player, frequency);
		boolean blockedByRoom = false;
		int lines = Math.min(9, requested.size());
		for (int i = 0; i < lines; i++) {
			StockLine request = requested.get(i);
			if (request.stack.isEmpty() || request.count <= 0)
				continue;
			int have = countOf(stock, request.stack);
			if (have <= 0)
				continue;
			int room = roomFor(player, request.stack);
			if (room <= 0) {
				blockedByRoom = true;
				continue;
			}
			int want = Math.min(request.count, room);
			if (have < BigItemStack.INF)
				want = Math.min(want, have);
			int got = extractToInventory(player, frequency, request.stack, want);
			if (got > 0)
				taken.add(new StockLine(request.stack.copyWithCount(1), got));
		}

		if (taken.isEmpty()) {
			player.displayClientMessage(Component.translatable(blockedByRoom
				? "message.stockterminal.full" : "message.stockterminal.missing"), true);
			return taken;
		}
		if (blockedByRoom)
			player.displayClientMessage(Component.translatable("message.stockterminal.full"), true);
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
			SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.35f, 1.15f);
		return taken;
	}

	/**
	 * Real package request. A blank address is never sent; that path is {@link #pullOrder}.
	 * The returned lines are the ones actually queued. Lines with no stock stay out of the list
	 * so the client can keep them in the order. An empty list means nothing was sent.
	 */
	public static List<StockLine> send(ServerPlayer player, UUID frequency, List<StockLine> requested, String address) {
		if (address == null || address.isBlank())
			return List.of();
		Collection<LogisticallyLinkedBehaviour> links = present(frequency);
		if (links.isEmpty()) {
			player.displayClientMessage(Component.translatable("message.stockterminal.missing"), true);
			return List.of();
		}
		if (!links.iterator().next().mayInteractMessage(player))
			return List.of();

		List<StockLine> stock = snapshot(player, frequency);
		List<BigItemStack> ordered = new ArrayList<>();
		int lines = Math.min(9, requested.size());
		for (int i = 0; i < lines; i++) {
			StockLine request = requested.get(i);
			if (request.stack.isEmpty() || request.count <= 0)
				continue;
			int have = countOf(stock, request.stack);
			if (have <= 0)
				continue;
			int count = have >= BigItemStack.INF ? Math.min(request.count, 9999) : Math.min(request.count, have);
			if (count <= 0)
				continue;
			ordered.add(new BigItemStack(request.stack.copyWithCount(1), count));
		}
		if (ordered.isEmpty()) {
			player.displayClientMessage(Component.translatable("message.stockterminal.missing"), true);
			return List.of();
		}

		var requests = LogisticsManager.findPackagersForRequest(frequency,
			com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts.simple(ordered), null, address);
		if (requests.isEmpty()) {
			player.displayClientMessage(Component.translatable("message.stockterminal.unsent"), true);
			return List.of();
		}
		for (PackagerBlockEntity packager : requests.keySet()) {
			if (packager.isTooBusyFor(LogisticallyLinkedBehaviour.RequestType.PLAYER)) {
				player.displayClientMessage(Component.translatable("message.stockterminal.busy"), true);
				return List.of();
			}
		}
		List<StockLine> shipped = queued(requests.values());
		if (shipped.isEmpty()) {
			player.displayClientMessage(Component.translatable("message.stockterminal.unsent"), true);
			return List.of();
		}
		LogisticsManager.performPackageRequests(requests);
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
			SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8f, 1.1f);
		return shipped;
	}

	private static List<StockLine> queued(Iterable<PackagingRequest> requests) {
		List<StockLine> shipped = new ArrayList<>();
		for (PackagingRequest request : requests) {
			int count = request.getCount();
			ItemStack item = request.item();
			if (count <= 0 || item.isEmpty())
				continue;
			StockLine existing = null;
			for (StockLine line : shipped) {
				if (ItemStack.isSameItemSameComponents(line.stack, item)) {
					existing = line;
					break;
				}
			}
			if (existing == null)
				shipped.add(new StockLine(item.copyWithCount(1), count));
			else
				existing.count += count;
		}
		return shipped;
	}

	private static int extractToInventory(ServerPlayer player, UUID frequency, ItemStack requested, int want) {
		if (want <= 0)
			return 0;
		int remaining = want;
		ItemStack gathered = ItemStack.EMPTY;
		Set<IItemHandler> seen = Collections.newSetFromMap(new IdentityHashMap<>());

		for (LogisticallyLinkedBehaviour link : present(frequency)) {
			if (!(link.blockEntity instanceof PackagerLinkBlockEntity packagerLink))
				continue;
			PackagerBlockEntity packager = packagerLink.getPackager();
			if (packager == null)
				continue;
			IItemHandler inventory = packager.targetInventory.getInventory();
			if (inventory == null || inventory instanceof PackagerItemHandler || !seen.add(inventory))
				continue;

			boolean tookHere = false;
			for (int slot = 0; slot < inventory.getSlots() && remaining > 0; slot++) {
				ItemStack simulated = inventory.extractItem(slot, remaining, true);
				if (simulated.isEmpty() || !ItemStack.isSameItemSameComponents(simulated, requested))
					continue;
				ItemStack extracted = inventory.extractItem(slot, simulated.getCount(), false);
				if (extracted.isEmpty())
					continue;
				if (gathered.isEmpty())
					gathered = extracted;
				else
					gathered.grow(extracted.getCount());
				remaining -= extracted.getCount();
				tookHere = true;
			}
			if (tookHere)
				packagerLink.playEffect();
			if (remaining <= 0)
				break;
		}

		int got = gathered.getCount();
		if (got <= 0)
			return 0;

		int max = Math.max(1, gathered.getMaxStackSize());
		while (!gathered.isEmpty()) {
			int slice = Math.min(gathered.getCount(), max);
			ItemHandlerHelper.giveItemToPlayer(player, gathered.copyWithCount(slice));
			gathered.shrink(slice);
		}

		var accurate = LogisticsManager.ACCURATE_SUMMARIES.getIfPresent(frequency);
		if (accurate != null)
			accurate.add(requested, -Math.min(accurate.getCountOf(requested), got));
		return got;
	}

	private static int countOf(List<StockLine> lines, ItemStack stack) {
		for (StockLine line : lines) {
			if (ItemStack.isSameItemSameComponents(line.stack, stack))
				return line.count;
		}
		return 0;
	}

	private static Collection<LogisticallyLinkedBehaviour> present(UUID frequency) {
		return LogisticallyLinkedBehaviour.getAllPresent(frequency, true);
	}

	private static void add(List<StockLine> lines, ItemStack stack, int count) {
		int incoming = count < 0 ? BigItemStack.INF : Math.min(count, BigItemStack.INF);
		for (StockLine line : lines) {
			if (!ItemStack.isSameItemSameComponents(line.stack, stack))
				continue;
			if (line.count >= BigItemStack.INF || incoming >= BigItemStack.INF)
				line.count = BigItemStack.INF;
			else
				line.count = (int) Math.min(BigItemStack.INF, (long) line.count + incoming);
			return;
		}
		lines.add(new StockLine(stack.copyWithCount(1), incoming));
	}

	private static int roomFor(ServerPlayer player, ItemStack requested) {
		int max = Math.max(1, requested.getMaxStackSize());
		int room = 0;
		Inventory inventory = player.getInventory();
		for (int slot = 0; slot < 36; slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (stack.isEmpty())
				room += max;
			else if (ItemStack.isSameItemSameComponents(stack, requested))
				room += max - stack.getCount();
		}
		return room;
	}
}
