package dev.luckysugar.stockterminal;

import net.minecraft.world.item.ItemStack;

public final class StockLine {
	public final ItemStack stack;
	public int count;

	public StockLine(ItemStack stack, int count) {
		this.stack = stack;
		this.count = count;
	}
}
