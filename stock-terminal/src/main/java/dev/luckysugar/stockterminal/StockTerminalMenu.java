package dev.luckysugar.stockterminal;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import dev.luckysugar.stockterminal.network.SnapshotPayload;

public class StockTerminalMenu extends AbstractContainerMenu {
	public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, StockTerminalMod.MOD_ID);
	public static final DeferredHolder<MenuType<?>, MenuType<StockTerminalMenu>> TYPE = MENUS.register("stock_terminal",
		() -> IMenuTypeExtension.create(StockTerminalMenu::fromNetwork));

	public final UUID frequency;
	public final List<StockLine> lines = new ArrayList<>();
	private final Player player;
	private int tick;
	private boolean dirty = true;

	public StockTerminalMenu(int id, Inventory inventory, UUID frequency) {
		super(TYPE.get(), id);
		this.player = inventory.player;
		this.frequency = frequency;
	}

	public static StockTerminalMenu fromNetwork(int id, Inventory inventory, net.minecraft.network.RegistryFriendlyByteBuf buf) {
		return new StockTerminalMenu(id, inventory, buf.readUUID());
	}

	public void replace(List<StockLine> next) {
		lines.clear();
		lines.addAll(next);
	}

	public void markDirty() {
		dirty = true;
	}

	public void pushNow(ServerPlayer serverPlayer) {
		dirty = false;
		PacketDistributor.sendToPlayer(serverPlayer, new SnapshotPayload(StockPull.snapshot(serverPlayer, frequency)));
	}

	@Override
	public void broadcastChanges() {
		super.broadcastChanges();
		if (!(player instanceof ServerPlayer serverPlayer))
			return;
		if (!dirty && (tick++ % 10) != 0)
			return;
		pushNow(serverPlayer);
	}

	@Override
	public boolean stillValid(Player player) {
		for (int n = 0; n < 37; n++) {
			int slot = n < 36 ? n : 40;
			ItemStack stack = player.getInventory().getItem(slot);
			TerminalLink link = StockTerminalItem.linkOf(stack);
			if (link != null && frequency.equals(link.frequency()))
				return true;
		}
		return CurioStacks.any(player, stack -> {
			TerminalLink link = StockTerminalItem.linkOf(stack);
			return link != null && frequency.equals(link.frequency());
		});
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		return ItemStack.EMPTY;
	}
}
