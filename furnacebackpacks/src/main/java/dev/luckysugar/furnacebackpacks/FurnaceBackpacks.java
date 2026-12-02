package dev.luckysugar.furnacebackpacks;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(FurnaceBackpacks.MOD_ID)
public class FurnaceBackpacks {
	public static final String MOD_ID = "furnacebackpacks";
	public static final Logger LOGGER = LogUtils.getLogger();

	public FurnaceBackpacks() {
		LOGGER.info("Furnace backpack smelters are active. Tiered auto-smelters use the existing auto-smelting upgrade and Iron Furnaces cook times.");
	}
}
