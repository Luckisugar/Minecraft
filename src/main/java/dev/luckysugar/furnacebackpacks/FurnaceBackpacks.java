package dev.luckysugar.furnacebackpacks;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(FurnaceBackpacks.MOD_ID)
public class FurnaceBackpacks {
	public static final String MOD_ID = "furnacebackpacks";
	public static final Logger LOGGER = LogUtils.getLogger();

	public FurnaceBackpacks(IEventBus modBus) {
		FurnaceItems.register(modBus);
		modBus.addListener(this::commonSetup);
		LOGGER.info("Furnace backpack upgrades are registered. Cook times come from Iron Furnaces.");
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(FurnaceItems::registerUpgradeContainers);
	}
}
