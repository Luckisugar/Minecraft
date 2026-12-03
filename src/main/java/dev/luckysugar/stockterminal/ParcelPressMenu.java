package dev.luckysugar.stockterminal;

import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.world.inventory.MenuType;
import dev.luckysugar.stockterminal.network.ParcelAddressPayload;

public class ParcelPressMenu extends AbstractContainerMenu {
	public static final int GUI_WIDTH = 226;
	public static final int GUI_HEIGHT = 216;
	public static final int PACKAGE_X = 105;
	public static final int PACKAGE_Y = 26;
	public static final int CONTENT_X = 25;
	public static final int CONTENT_Y = 145;
	public static final int PLAYER_X = 33;
	public static final int PLAYER_Y = 56;
	public static final int HOTBAR_Y = 114;

	public static final DeferredHolder<MenuType<?>, MenuType<ParcelPressMenu>> TYPE =
		StockTerminalMenu.MENUS.register("parcel_press",
			() -> IMenuTypeExtension.create((id, inventory, buf) -> new ParcelPressMenu(
				id, inventory, buf.readVarInt(), buf.readUtf(), buf.readVarInt(), buf.readUtf())));

	private final ItemStackHandler contents = new ItemStackHandler(10);
	private final int sourceSlot;
	private final String curioId;
	private final int curioIndex;
	private final String openedAddress;

	public ParcelPressMenu(int id, Inventory inventory, int sourceSlot, String curioId, int curioIndex, String address) {
		super(TYPE.get(), id);
		this.sourceSlot = sourceSlot;
		this.curioId = curioId == null ? "" : curioId;
		this.curioIndex = curioIndex;
		this.openedAddress = address == null ? "" : address;
		addSlot(new SlotItemHandler(contents, 0, PACKAGE_X, PACKAGE_Y) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return PackageItem.isPackage(stack);
			}
		});
		for (int column = 0; column < 9; column++) {
			addSlot(new SlotItemHandler(contents, column + 1, CONTENT_X + column * 20, CONTENT_Y) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return !stack.isEmpty()
						&& !PackageItem.isPackage(stack)
						&& !(stack.getItem() instanceof ParcelPressItem);
				}
			});
		}
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				addSlot(lockedPlayerSlot(inventory, column + row * 9 + 9, PLAYER_X + column * 18, PLAYER_Y + row * 18));
			}
		}
		for (int column = 0; column < 9; column++) {
			addSlot(lockedPlayerSlot(inventory, column, PLAYER_X + column * 18, HOTBAR_Y));
		}
	}

	public String rememberedAddress() {
		return openedAddress;
	}

	private Slot lockedPlayerSlot(Inventory inventory, int index, int x, int y) {
		return new Slot(inventory, index, x, y) {
			@Override
			public boolean mayPickup(Player player) {
				return !isSourceSlot(this) && super.mayPickup(player);
			}

			@Override
			public boolean mayPlace(ItemStack stack) {
				return !isSourceSlot(this) && super.mayPlace(stack);
			}
		};
	}

	/** Player slots in this menu start at index 10. Content slots also use handler index 0, so index matters. */
	private boolean isSourceSlot(Slot slot) {
		return sourceSlot >= 0 && sourceSlot < 36 && slot.index >= 10 && slot.getContainerSlot() == sourceSlot;
	}

	private ItemStack sourceStack(Player player) {
		return CurioStacks.resolve(player, sourceSlot, curioId, curioIndex);
	}

	public void remember(Player player, String address) {
		ItemStack stack = sourceStack(player);
		if (!(stack.getItem() instanceof ParcelPressItem))
			return;
		ParcelPressItem.remember(stack, address);
		if (sourceSlot < 0)
			CurioStacks.writeBack(player, curioId, curioIndex, stack);
		if (player instanceof ServerPlayer)
			broadcastChanges();
	}

	public void pack(ServerPlayer serverPlayer, String address) {
		remember(serverPlayer, address);
		boolean any = false;
		for (int slot = 1; slot <= 9; slot++) {
			ItemStack content = contents.getStackInSlot(slot);
			if (!content.isEmpty() && !(content.getItem() instanceof ParcelPressItem)) {
				any = true;
				break;
			}
		}
		if (!any) {
			serverPlayer.displayClientMessage(Component.translatable("message.stockterminal.parcel_empty"), true);
			return;
		}
		if (serverPlayer.getInventory().getFreeSlot() < 0) {
			serverPlayer.displayClientMessage(Component.translatable("message.stockterminal.full"), true);
			return;
		}

		ItemStackHandler packed = new ItemStackHandler(9);
		for (int slot = 0; slot < 9; slot++) {
			ItemStack content = contents.getStackInSlot(slot + 1);
			if (content.getItem() instanceof ParcelPressItem)
				continue;
			packed.setStackInSlot(slot, content.copy());
		}
		ItemStack box = PackageItem.containing(packed);
		String trimmed = address == null ? "" : address.trim();
		if (trimmed.isEmpty())
			PackageItem.clearAddress(box);
		else
			PackageItem.addAddress(box, trimmed);
		for (int slot = 1; slot <= 9; slot++) {
			if (!(contents.getStackInSlot(slot).getItem() instanceof ParcelPressItem))
				contents.setStackInSlot(slot, ItemStack.EMPTY);
		}
		serverPlayer.getInventory().placeItemBackInInventory(box);
		serverPlayer.level().playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
			SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.7f, 1.2f);
		broadcastChanges();
	}

	public void unpack(ServerPlayer serverPlayer) {
		ItemStack box = contents.getStackInSlot(0);
		if (!PackageItem.isPackage(box)) {
			serverPlayer.displayClientMessage(Component.translatable("message.stockterminal.parcel_missing"), true);
			return;
		}
		for (int slot = 1; slot <= 9; slot++) {
			if (!contents.getStackInSlot(slot).isEmpty()) {
				serverPlayer.displayClientMessage(Component.translatable("message.stockterminal.parcel_blocked"), true);
				return;
			}
		}
		ItemStackHandler inside = PackageItem.getContents(box);
		String address = PackageItem.getAddress(box);
		for (int slot = 0; slot < 9; slot++)
			contents.setStackInSlot(slot + 1, inside.getStackInSlot(slot).copy());
		if (box.getCount() <= 1)
			contents.setStackInSlot(0, ItemStack.EMPTY);
		else
			box.shrink(1);
		String shown = address == null ? "" : address;
		remember(serverPlayer, shown);
		PacketDistributor.sendToPlayer(serverPlayer, new ParcelAddressPayload(shown));
		serverPlayer.level().playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
			SoundEvents.BUNDLE_REMOVE_ONE, SoundSource.PLAYERS, 0.7f, 1.1f);
		broadcastChanges();
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		if (!(player instanceof ServerPlayer))
			return;
		for (int slot = 0; slot < contents.getSlots(); slot++) {
			ItemStack stack = contents.getStackInSlot(slot);
			if (!stack.isEmpty())
				player.getInventory().placeItemBackInInventory(stack);
			contents.setStackInSlot(slot, ItemStack.EMPTY);
		}
	}

	@Override
	public boolean stillValid(Player player) {
		return sourceStack(player).getItem() instanceof ParcelPressItem;
	}

	@Override
	public void clicked(int slotId, int button, ClickType clickType, Player player) {
		if (slotId >= 0 && slotId < this.slots.size() && isSourceSlot(this.slots.get(slotId)))
			return;
		if (clickType == ClickType.SWAP && sourceSlot >= 0 && button == sourceSlot)
			return;
		super.clicked(slotId, button, clickType, player);
	}

	@Override
	public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
		if (isSourceSlot(slot))
			return false;
		return super.canTakeItemForPickAll(stack, slot);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		if (index < 0 || index >= this.slots.size())
			return ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot == null || !slot.hasItem() || isSourceSlot(slot))
			return ItemStack.EMPTY;
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		if (stack.getItem() instanceof ParcelPressItem) {
			if (index >= 37) {
				if (!moveItemStackTo(stack, 10, 37, false))
					return ItemStack.EMPTY;
			} else if (index >= 10) {
				if (!moveItemStackTo(stack, 37, 46, false))
					return ItemStack.EMPTY;
			} else if (!moveItemStackTo(stack, 10, 46, true)) {
				return ItemStack.EMPTY;
			}
		} else if (index < 10) {
			if (!moveItemStackTo(stack, 10, 46, true))
				return ItemStack.EMPTY;
		} else if (PackageItem.isPackage(stack)) {
			if (!moveItemStackTo(stack, 0, 1, false))
				return ItemStack.EMPTY;
		} else if (!moveItemStackTo(stack, 1, 10, false)) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty())
			slot.set(ItemStack.EMPTY);
		else
			slot.setChanged();
		return copy;
	}
}
