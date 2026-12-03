package dev.luckysugar.stockterminal;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

/** Loaded only after {@link CurioStacks} has confirmed Curios is installed. */
final class CurioBridge {
	private CurioBridge() {}

	static Optional<CurioStacks.Ref> find(Player player, Predicate<ItemStack> test) {
		return CuriosApi.getCuriosInventory(player).flatMap(handler -> {
			List<SlotResult> found = handler.findCurios(test);
			SlotResult pick = null;
			for (int i = 0; i < found.size(); i++) {
				SlotResult result = found.get(i);
				if (result.slotContext() == null || result.stack().isEmpty())
					continue;
				if (!result.slotContext().cosmetic()) {
					pick = result;
					break;
				}
				if (pick == null)
					pick = result;
			}
			if (pick == null)
				return Optional.empty();
			return Optional.of(new CurioStacks.Ref(pick.slotContext().identifier(), pick.slotContext().index()));
		});
	}

	static ItemStack stackAt(Player player, String id, int index) {
		return CuriosApi.getCuriosInventory(player)
			.flatMap(handler -> handler.findCurio(id, index))
			.map(SlotResult::stack)
			.orElse(ItemStack.EMPTY);
	}

	static void writeBack(Player player, String id, int index, ItemStack stack) {
		CuriosApi.getCuriosInventory(player).ifPresent(handler -> handler.setEquippedCurio(id, index, stack.copy()));
	}
}
