package dev.luckysugar.stockterminal;

import java.util.Optional;
import java.util.function.Predicate;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/**
 * Curios is optional. This class never mentions the Curios API.
 * {@link CurioBridge} is the only class that loads those types, and only after Curios is present.
 */
public final class CurioStacks {
	public record Ref(String id, int index) {}

	private CurioStacks() {}

	public static boolean loaded() {
		return ModList.get().isLoaded("curios");
	}

	public static Optional<Ref> find(Player player, Predicate<ItemStack> test) {
		if (!loaded() || player == null || test == null)
			return Optional.empty();
		return CurioBridge.find(player, test);
	}

	public static boolean any(Player player, Predicate<ItemStack> test) {
		return find(player, test).isPresent();
	}

	public static ItemStack stackAt(Player player, String id, int index) {
		if (!loaded() || player == null || !validId(id) || index < 0 || index > 64)
			return ItemStack.EMPTY;
		return CurioBridge.stackAt(player, id, index);
	}

	public static void writeBack(Player player, String id, int index, ItemStack stack) {
		if (!loaded() || player == null || stack == null || !validId(id) || index < 0 || index > 64)
			return;
		CurioBridge.writeBack(player, id, index, stack);
	}

	/** Inventory slot 0–40, or a curio when {@code slot} is negative. Re-resolved on the server. */
	public static ItemStack resolve(Player player, int slot, String curio, int index) {
		if (player == null)
			return ItemStack.EMPTY;
		if (slot >= 0) {
			if (slot > 40)
				return ItemStack.EMPTY;
			return player.getInventory().getItem(slot);
		}
		return stackAt(player, curio, index);
	}

	public static boolean validId(String id) {
		if (id == null || id.isEmpty() || id.length() > 64)
			return false;
		for (int i = 0; i < id.length(); i++) {
			char c = id.charAt(i);
			boolean ok = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
				|| c == '_' || c == '-' || c == '.' || c == '/' || c == ':';
			if (!ok)
				return false;
		}
		return true;
	}
}
