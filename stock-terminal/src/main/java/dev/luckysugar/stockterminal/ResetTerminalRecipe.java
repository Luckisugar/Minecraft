package dev.luckysugar.stockterminal;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class ResetTerminalRecipe extends CustomRecipe {
	public ResetTerminalRecipe(CraftingBookCategory category) {
		super(category);
	}

	@Override
	public boolean matches(CraftingInput input, Level level) {
		boolean found = false;
		for (int slot = 0; slot < input.size(); slot++) {
			ItemStack stack = input.getItem(slot);
			if (stack.isEmpty())
				continue;
			if (found || StockTerminalItem.linkOf(stack) == null)
				return false;
			found = true;
		}
		return found;
	}

	@Override
	public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
		return new ItemStack(StockTerminalMod.STOCK_TERMINAL.get());
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return width * height >= 1;
	}

	@Override
	public boolean isIncomplete() {
		return false;
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider registries) {
		return new ItemStack(StockTerminalMod.STOCK_TERMINAL.get());
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return StockTerminalMod.RESET_RECIPE.get();
	}
}
