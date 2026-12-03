package dev.luckysugar.furnacebackpacks;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.p3pp3rf1y.sophisticatedbackpacks.Config;
import net.p3pp3rf1y.sophisticatedcore.upgrades.cooking.AutoSmeltingUpgradeItem;

import java.util.List;

public class TieredAutoSmeltingItem extends AutoSmeltingUpgradeItem {
	private final FurnaceTier tier;

	public TieredAutoSmeltingItem(FurnaceTier tier) {
		super(Config.SERVER.autoSmeltingUpgrade, Config.SERVER.maxUpgradesPerStorage);
		this.tier = tier;
	}

	@Override
	public int getMaxStackSize(ItemStack stack) {
		return 1;
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, context, tooltip, flag);
		String key = tier.batches() ? "item.furnacebackpacks.batch" : "item.furnacebackpacks.speed";
		tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
	}
}
