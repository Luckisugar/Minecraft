package dev.luckysugar.furnacebackpacks;

import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeSlotChangeResult;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeItem;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeHandler;

import java.util.UUID;

@GameTestHolder(FurnaceBackpacks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class UpgradeInsertGameTest {
	private UpgradeInsertGameTest() {
	}

	@GameTest(template = "empty", timeoutTicks = 100)
	public static void tieredCookingUpgradesSlot(GameTestHelper helper) {
		assertOneCookingUpgrade(helper, new ItemStack(FurnaceItems.COPPER.get()), new ItemStack(FurnaceItems.SMELT_COPPER.get()), true);
		assertOneCookingUpgrade(helper, new ItemStack(FurnaceItems.SMELT_IRON.get()), new ItemStack(FurnaceItems.IRON.get()), false);
		helper.succeed();
	}

	private static void assertOneCookingUpgrade(GameTestHelper helper, ItemStack first, ItemStack second, boolean expectAutoScreen) {
		ItemStack backpackStack = new ItemStack(ModItems.NETHERITE_BACKPACK.get());
		IBackpackWrapper wrapper = BackpackWrapper.fromStack(backpackStack);
		// A fresh stack has no contents uuid, and getUpgradeHandler then returns the empty noop
		// handler. The real netherite backpack stores 7 upgrade slots; the game-test config
		// supplier can report 0, so write both before the handler is created.
		wrapper.setContentsUuid(UUID.randomUUID());
		wrapper.setSlotNumbers(108, 7);
		UpgradeHandler upgrades = wrapper.getUpgradeHandler();
		if (upgrades.getSlots() < 2) {
			helper.fail("Netherite backpack has " + upgrades.getSlots() + " upgrade slots");
			return;
		}
		IUpgradeItem<?> firstItem = (IUpgradeItem<?>) first.getItem();
		UpgradeSlotChangeResult allowed = firstItem.canAddUpgradeTo(wrapper, first, true, false);
		if (!allowed.successful()) {
			helper.fail(first.getItem() + " was refused by an empty backpack: " + allowed);
			return;
		}
		ItemStack leftover = upgrades.insertItem(0, first.copy(), false);
		ItemStack stored = upgrades.getStackInSlot(0);
		if (!leftover.isEmpty() || stored.isEmpty() || stored.getItem() != first.getItem()) {
			helper.fail(first.getItem() + " did not stay in the upgrade slot");
			return;
		}
		IUpgradeWrapper installed = upgrades.getSlotWrappers().get(0);
		if (installed == null) {
			helper.fail(first.getItem() + " inserted but no furnace wrapper was created");
			return;
		}
		ServerPlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "furnace-test"));
		boolean screen = UpgradeContainerRegistry.instantiateContainer(player, 0, installed).isPresent();
		if (screen != expectAutoScreen && !screen) {
			helper.fail(first.getItem() + " has no furnace settings screen");
			return;
		}
		if (!screen) {
			helper.fail(first.getItem() + " has no furnace settings screen");
			return;
		}
		IUpgradeItem<?> secondItem = (IUpgradeItem<?>) second.getItem();
		UpgradeSlotChangeResult blocked = secondItem.canAddUpgradeTo(wrapper, second, true, false);
		if (blocked.successful()) {
			helper.fail("A second cooking upgrade was allowed beside " + first.getItem());
		}
	}
}
