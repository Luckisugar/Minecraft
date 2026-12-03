package dev.luckysugar.stockterminal.client;

import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.AddressEditBox;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.trains.station.NoShadowFontWrapper;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.luckysugar.stockterminal.ParcelPressMenu;
import dev.luckysugar.stockterminal.network.ParcelAddressEditPayload;
import dev.luckysugar.stockterminal.network.ParcelPressPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;

public class ParcelPressScreen extends AbstractContainerScreen<ParcelPressMenu> {
	private AddressEditBox addressBox;
	private String lastSent = "";

	public ParcelPressScreen(ParcelPressMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		imageWidth = ParcelPressMenu.GUI_WIDTH;
		imageHeight = ParcelPressMenu.GUI_HEIGHT;
	}

	@Override
	protected void init() {
		boolean first = addressBox == null;
		String previous = first ? menu.rememberedAddress() : addressBox.getValue();
		if (first)
			lastSent = previous == null ? "" : previous.trim();
		super.init();
		addressBox = new AddressEditBox(this, new NoShadowFontWrapper(font), leftPos + 27, topPos + imageHeight - 36, 92, 10, true);
		addressBox.setTextColor(0x714A40);
		addressBox.setMaxLength(128);
		addressBox.setValue(previous == null ? "" : previous);
		addRenderableWidget(addressBox);
	}

	public void setAddress(String address) {
		String value = address == null ? "" : address;
		if (addressBox != null)
			addressBox.setValue(value);
		lastSent = value.trim();
	}

	private void syncAddress() {
		if (addressBox == null)
			return;
		String value = addressBox.getValue().trim();
		if (value.length() > 128)
			value = value.substring(0, 128);
		if (value.equals(lastSent))
			return;
		lastSent = value;
		PacketDistributor.sendToServer(new ParcelAddressEditPayload(value));
	}

	private boolean hasContents() {
		for (int slot = 1; slot <= 9; slot++) {
			if (!menu.getSlot(slot).getItem().isEmpty())
				return true;
		}
		return false;
	}

	private boolean hasPackage() {
		return PackageItem.isPackage(menu.getSlot(0).getItem());
	}

	private boolean unpacking() {
		return hasPackage() && !hasContents();
	}

	private void pack() {
		PacketDistributor.sendToServer(new ParcelPressPayload(true, addressBox.getValue().trim()));
	}

	private void unpack() {
		PacketDistributor.sendToServer(new ParcelPressPayload(false, ""));
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		if (addressBox != null)
			addressBox.tick();
	}

	/** Title ribbon only. Header rows 16-35 are the stock-keeper search groove. */
	private static final int RIBBON_HEIGHT = 16;

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		int x = leftPos;
		int y = topPos;
		graphics.blit(Create.asResource("textures/gui/stock_keeper.png"),
			x - 15, y, 256, RIBBON_HEIGHT,
			0.0F, 0.0F, 256, RIBBON_HEIGHT, 256, 256);
		y += RIBBON_HEIGHT;
		int bodyCount = (imageHeight - RIBBON_HEIGHT
			- AllGuiTextures.STOCK_KEEPER_REQUEST_FOOTER.getHeight()) / AllGuiTextures.STOCK_KEEPER_REQUEST_BODY.getHeight();
		for (int i = 0; i < bodyCount; i++) {
			AllGuiTextures.STOCK_KEEPER_REQUEST_BODY.render(graphics, x - 15, y);
			y += AllGuiTextures.STOCK_KEEPER_REQUEST_BODY.getHeight();
		}
		AllGuiTextures.STOCK_KEEPER_REQUEST_FOOTER.render(graphics, x - 15, y);

		graphics.drawString(font, title, x + imageWidth / 2 - font.width(title) / 2, topPos + 4, 0x714A40, false);

		AllGuiTextures.STOCK_KEEPER_REQUEST_SLOT.render(graphics, x + ParcelPressMenu.PACKAGE_X - 1, topPos + ParcelPressMenu.PACKAGE_Y - 1);
		Component slotLabel = Component.translatable("gui.stockterminal.parcel_slot");
		graphics.drawString(font, slotLabel, x + ParcelPressMenu.PLAYER_X, topPos + ParcelPressMenu.PACKAGE_Y + 4, 0xF8F8EC, false);

		Component inventoryLabel = Component.translatable("container.inventory");
		graphics.drawString(font, inventoryLabel, x + ParcelPressMenu.PLAYER_X, topPos + ParcelPressMenu.PLAYER_Y - 12, 0xF8F8EC, false);
		for (Slot slot : menu.slots) {
			if (slot.index >= 10)
				AllGuiTextures.STOCK_KEEPER_REQUEST_SLOT.render(graphics, x + slot.x - 1, topPos + slot.y - 1);
		}

		if (addressBox != null && addressBox.getValue().isBlank() && !addressBox.isFocused()) {
			Component placeholder = Component.translatable("create.gui.stock_keeper.package_address").withStyle(ChatFormatting.ITALIC);
			graphics.drawString(font, placeholder, addressBox.getX(), addressBox.getY(), 0xCDBCA8, false);
		}

		if (confirmHovered(mouseX, mouseY))
			AllGuiTextures.STOCK_KEEPER_REQUEST_SEND_HOVER.render(graphics, x + imageWidth - 81, topPos + imageHeight - 41);

		Component action = Component.translatable(unpacking() ? "gui.stockterminal.unpack" : "gui.stockterminal.pack");
		graphics.drawString(font, action, x + imageWidth - 42 - font.width(action) / 2, topPos + imageHeight - 35, 0x252525, false);
	}

	private boolean confirmHovered(double mouseX, double mouseY) {
		int confirmX = leftPos + 143;
		int confirmY = topPos + imageHeight - 39;
		return mouseX >= confirmX && mouseX < confirmX + 78 && mouseY >= confirmY && mouseY < confirmY + 18;
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (button == 1 && addressBox != null && addressBox.isMouseOver(mouseX, mouseY)) {
			addressBox.setValue("");
			syncAddress();
			return true;
		}
		if (button == 0 && confirmHovered(mouseX, mouseY)) {
			if (unpacking())
				unpack();
			else
				pack();
			if (minecraft != null && minecraft.player != null)
				minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 1f, 1f);
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (addressBox != null && addressBox.isFocused()) {
			if (keyCode == 256) {
				addressBox.setFocused(false);
				return true;
			}
			boolean typed = addressBox.keyPressed(keyCode, scanCode, modifiers);
			syncAddress();
			return typed;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public boolean charTyped(char codePoint, int modifiers) {
		if (addressBox != null && addressBox.isFocused() && addressBox.charTyped(codePoint, modifiers)) {
			syncAddress();
			return true;
		}
		return super.charTyped(codePoint, modifiers);
	}
}
