package dev.luckysugar.stockterminal.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.mojang.blaze3d.systems.RenderSystem;
import com.simibubi.create.content.logistics.AddressEditBox;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.trains.station.NoShadowFontWrapper;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.luckysugar.stockterminal.StockLine;
import dev.luckysugar.stockterminal.StockTerminalMenu;
import dev.luckysugar.stockterminal.network.OrderPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class StockTerminalScreen extends AbstractContainerScreen<StockTerminalMenu> {
	private static final int COLS = 9;
	private static final int SLOT = 20;
	private static final AllGuiTextures NUMBERS = AllGuiTextures.NUMBERS;

	private final List<StockLine> shown = new ArrayList<>();
	private final List<StockLine> order = new ArrayList<>();
	private EditBox searchBox;
	private AddressEditBox addressBox;
	private String lastQuery = "";
	private int scroll;
	private int token;
	private int waitTicks;
	private int successTicks;
	private boolean lastWasSend;
	private List<StockLine> inflight = List.of();

	public StockTerminalScreen(StockTerminalMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		imageWidth = 226;
		imageHeight = 136;
	}

	@Override
	protected void init() {
		int header = AllGuiTextures.STOCK_KEEPER_REQUEST_HEADER.getHeight();
		int body = AllGuiTextures.STOCK_KEEPER_REQUEST_BODY.getHeight();
		int footer = AllGuiTextures.STOCK_KEEPER_REQUEST_FOOTER.getHeight();
		int height = Minecraft.getInstance().getWindow().getGuiScaledHeight() - 10;
		height -= Mth.positiveModulo(height - header - footer, body);
		imageHeight = Math.min(height, header + footer + body * 17);

		String previousSearch = searchBox == null ? "" : searchBox.getValue();
		String previousAddress = addressBox == null ? "" : addressBox.getValue();
		super.init();

		searchBox = new EditBox(new NoShadowFontWrapper(font), leftPos + 71, topPos + 22, 100, 9,
			Component.translatable("create.gui.stock_keeper.search_items"));
		searchBox.setMaxLength(50);
		searchBox.setBordered(false);
		searchBox.setTextColor(0x4A2D31);
		searchBox.setValue(previousSearch);
		addWidget(searchBox);

		addressBox = new AddressEditBox(this, new NoShadowFontWrapper(font), leftPos + 27, topPos + imageHeight - 36, 92, 10, true);
		addressBox.setTextColor(0x714A40);
		addressBox.setValue(previousAddress);
		addRenderableWidget(addressBox);

		lastQuery = previousSearch;
		refilter();
	}

	public void accept(List<StockLine> lines) {
		refilter();
		if (waitTicks == 0)
			clampOrderToStock();
	}

	public void apply(int token, boolean sent, List<StockLine> taken) {
		if (token != this.token)
			return;
		waitTicks = 0;
		if (sent)
			subtract(taken.isEmpty() ? inflight : taken);
		else
			subtract(taken);
		inflight = List.of();
		lastWasSend = sent;
		if ((sent || !taken.isEmpty()) && order.isEmpty())
			successTicks = 1;
		clampOrderToStock();
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		if (addressBox != null)
			addressBox.tick();
		if (waitTicks > 0)
			waitTicks--;
		if (successTicks > 0 && order.isEmpty())
			successTicks++;
		else if (!order.isEmpty())
			successTicks = 0;
		if (successTicks > 40)
			successTicks = 0;
		if (searchBox == null)
			return;
		if (!searchBox.getValue().equals(lastQuery)) {
			lastQuery = searchBox.getValue();
			scroll = 0;
			refilter();
		}
	}

	private void refilter() {
		shown.clear();
		String query = lastQuery.toLowerCase(Locale.ROOT);
		boolean mod = query.startsWith("@");
		boolean tag = query.startsWith("#");
		String value = (mod || tag) ? query.substring(1) : query;
		for (StockLine line : menu.lines) {
			if (line.stack.isEmpty() || line.count == 0)
				continue;
			if (!value.isBlank() && !matches(line.stack, value, mod, tag))
				continue;
			shown.add(line);
		}
		shown.sort(Comparator
			.comparingInt((StockLine line) -> line.count >= BigItemStack.INF ? 0 : 1)
			.thenComparing((StockLine line) -> line.count, Comparator.reverseOrder())
			.thenComparing(line -> line.stack.getHoverName().getString(), String.CASE_INSENSITIVE_ORDER));
		scroll = Mth.clamp(scroll, 0, maxScroll());
	}

	private static boolean matches(ItemStack stack, String value, boolean mod, boolean tag) {
		if (mod)
			return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().contains(value);
		if (tag)
			return stack.getTags().anyMatch(key -> key.location().toString().contains(value));
		String name = stack.getHoverName().getString().toLowerCase(Locale.ROOT);
		String path = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
		return name.contains(value) || path.contains(value);
	}

	private int itemsTop() {
		return topPos + 33;
	}

	private int itemsBottom() {
		return topPos + imageHeight - 80;
	}

	private int orderY() {
		return topPos + imageHeight - 72;
	}

	private int visibleRows() {
		return Math.max(1, (itemsBottom() - itemsTop()) / SLOT);
	}

	private int rowCount() {
		return (shown.size() + COLS - 1) / COLS;
	}

	private int maxScroll() {
		return Math.max(0, rowCount() - visibleRows());
	}

	private int itemsX() {
		return leftPos + (imageWidth - COLS * SLOT) / 2 + 1;
	}

	private boolean addressBlank() {
		return addressBox == null || addressBox.getValue().isBlank();
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		int x = leftPos;
		int y = topPos;
		AllGuiTextures.STOCK_KEEPER_REQUEST_HEADER.render(graphics, x - 15, y);
		y += AllGuiTextures.STOCK_KEEPER_REQUEST_HEADER.getHeight();
		int bodyCount = (imageHeight - AllGuiTextures.STOCK_KEEPER_REQUEST_HEADER.getHeight()
			- AllGuiTextures.STOCK_KEEPER_REQUEST_FOOTER.getHeight()) / AllGuiTextures.STOCK_KEEPER_REQUEST_BODY.getHeight();
		for (int i = 0; i < bodyCount; i++) {
			AllGuiTextures.STOCK_KEEPER_REQUEST_BODY.render(graphics, x - 15, y);
			y += AllGuiTextures.STOCK_KEEPER_REQUEST_BODY.getHeight();
		}
		AllGuiTextures.STOCK_KEEPER_REQUEST_FOOTER.render(graphics, x - 15, y);

		Component titleText = Component.translatable("gui.stockterminal.title");
		graphics.drawString(font, titleText, x + imageWidth / 2 - font.width(titleText) / 2, topPos + 4, 0x714A40, false);

		if (addressBlank() && !addressBox.isFocused()) {
			Component placeholder = Component.translatable("create.gui.stock_keeper.package_address").withStyle(ChatFormatting.ITALIC);
			graphics.drawString(font, placeholder, addressBox.getX(), addressBox.getY(), 0xCDBCA8, false);
		}

		boolean justSent = order.isEmpty() && successTicks > 0;
		if (confirmHovered(mouseX, mouseY) && !justSent)
			AllGuiTextures.STOCK_KEEPER_REQUEST_SEND_HOVER.render(graphics, x + imageWidth - 81, topPos + imageHeight - 41);

		Component action = Component.translatable(addressBlank() ? "gui.stockterminal.get" : "gui.stockterminal.send");
		graphics.drawString(font, action, x + imageWidth - 42 - font.width(action) / 2, topPos + imageHeight - 35, 0x252525, false);

		if (justSent) {
			Component msg = Component.translatable(lastWasSend ? "gui.stockterminal.sent" : "gui.stockterminal.got");
			graphics.drawString(font, msg, x + imageWidth / 2 - font.width(msg) / 2, orderY() + 5, 0x8C5D4B, false);
		}

		for (int index = 0; index < order.size() && index < COLS; index++) {
			int cellX = itemsX() + index * SLOT;
			renderEntry(graphics, order.get(index), order.get(index).count, cellX, orderY(), false, index == hoveredOrder(mouseX, mouseY));
		}

		int itemWindowX = x + 21;
		int itemWindowY = topPos + 17;
		graphics.enableScissor(itemWindowX - 5, itemWindowY, itemWindowX + 194, itemsBottom());

		for (int sliceY = itemWindowY; sliceY < itemsBottom(); sliceY += AllGuiTextures.STOCK_KEEPER_REQUEST_BG.getHeight())
			AllGuiTextures.STOCK_KEEPER_REQUEST_BG.render(graphics, x + 22, sliceY);

		int start = scroll * COLS;
		int visible = visibleRows() * COLS;
		int hovered = hoveredIndex(mouseX, mouseY);
		for (int index = 0; index < visible && start + index < shown.size(); index++) {
			int col = index % COLS;
			int row = index / COLS;
			int cellX = itemsX() + col * SLOT;
			int cellY = itemsTop() + row * SLOT;
			int shownIndex = start + index;
			StockLine line = shown.get(shownIndex);
			renderEntry(graphics, line, remaining(line), cellX, cellY, true, shownIndex == hovered);
		}
		graphics.disableScissor();

		AllGuiTextures.STOCK_KEEPER_REQUEST_SEARCH.render(graphics, x + 42, searchBox.getY() - 5);
		if (searchBox.getValue().isBlank() && !searchBox.isFocused()) {
			Component hint = searchBox.getMessage();
			graphics.drawString(font, hint, x + imageWidth / 2 - font.width(hint) / 2, searchBox.getY(), 0x4A2D31, false);
		}
		searchBox.render(graphics, mouseX, mouseY, partialTick);

		if (shown.isEmpty()) {
			Component empty = Component.translatable("gui.stockterminal.empty");
			graphics.drawString(font, empty, x + imageWidth / 2 - font.width(empty) / 2, itemsTop() + 24, 0x4A2D31, false);
		}
	}

	private void renderEntry(GuiGraphics graphics, StockLine line, int displayCount, int cellX, int cellY, boolean slotBackground, boolean hovered) {
		if (slotBackground)
			AllGuiTextures.STOCK_KEEPER_REQUEST_SLOT.render(graphics, cellX, cellY);
		if (displayCount <= 0)
			return;
		graphics.pose().pushPose();
		if (hovered) {
			graphics.pose().translate(cellX + 10, cellY + 10, 100);
			graphics.pose().scale(1.075f, 1.075f, 1);
			graphics.pose().translate(-(cellX + 10), -(cellY + 10), 0);
		}
		graphics.renderItem(line.stack, cellX + 1, cellY + 1);
		graphics.pose().popPose();
		if (displayCount > 1)
			drawItemCount(graphics, displayCount, cellX, cellY);
	}

	private void drawItemCount(GuiGraphics graphics, int count, int cellX, int cellY) {
		String text = count >= BigItemStack.INF ? "+"
			: count >= 1_000_000 ? (count / 1_000_000) + "m"
			: count >= 10_000 ? (count / 1_000) + "k"
			: count >= 1_000 ? ((count * 10) / 1_000) / 10f + "k"
			: count >= 100 ? Integer.toString(count) : " " + count;
		if (text.isBlank())
			return;

		graphics.pose().pushPose();
		graphics.pose().translate(cellX, cellY, 200);
		int cursor = (int) Math.floor(-text.length() * 2.5);
		for (char c : text.toCharArray()) {
			int index = c - '0';
			int xOffset = index * 6;
			int spriteWidth = NUMBERS.getWidth();
			switch (c) {
				case ' ' -> {
					cursor += 4;
					continue;
				}
				case '.' -> {
					spriteWidth = 3;
					xOffset = 60;
				}
				case 'k' -> xOffset = 64;
				case 'm' -> {
					spriteWidth = 7;
					xOffset = 70;
				}
				case '+' -> {
					spriteWidth = 9;
					xOffset = 84;
				}
				default -> {
				}
			}
			RenderSystem.enableBlend();
			graphics.blit(NUMBERS.getLocation(), 14 + cursor, 10, 0, NUMBERS.getStartX() + xOffset, NUMBERS.getStartY(),
				spriteWidth, NUMBERS.getHeight(), 256, 256);
			cursor += spriteWidth - 1;
		}
		graphics.pose().popPose();
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		int orderIndex = hoveredOrder(mouseX, mouseY);
		if (orderIndex >= 0) {
			graphics.renderTooltip(font, order.get(orderIndex).stack, mouseX, mouseY);
			return;
		}
		int hovered = hoveredIndex(mouseX, mouseY);
		if (hovered >= 0) {
			StockLine line = shown.get(hovered);
			if (remaining(line) <= 0)
				return;
			List<Component> tip = new ArrayList<>(getTooltipFromItem(minecraft, line.stack));
			int left = remaining(line);
			String count = left >= BigItemStack.INF ? "\u221e" : Integer.toString(left);
			tip.add(Component.literal(count));
			graphics.renderComponentTooltip(font, tip, mouseX, mouseY);
		}
	}

	private int hoveredIndex(double mouseX, double mouseY) {
		int localX = (int) mouseX - itemsX();
		int localY = (int) mouseY - itemsTop();
		if (localX < 0 || localY < 0 || localY >= visibleRows() * SLOT)
			return -1;
		int col = localX / SLOT;
		int row = localY / SLOT;
		if (col >= COLS || localX % SLOT > 16)
			return -1;
		int index = (scroll + row) * COLS + col;
		return index >= 0 && index < shown.size() ? index : -1;
	}

	private int hoveredOrder(double mouseX, double mouseY) {
		int localX = (int) mouseX - itemsX();
		int localY = (int) mouseY - orderY();
		if (localX < 0 || localY < 0 || localY >= SLOT)
			return -1;
		int col = localX / SLOT;
		if (col >= order.size() || localX % SLOT > 16)
			return -1;
		return col;
	}

	private boolean confirmHovered(double mouseX, double mouseY) {
		int confirmX = leftPos + 143;
		int confirmY = topPos + imageHeight - 39;
		return mouseX >= confirmX && mouseX < confirmX + 78 && mouseY >= confirmY && mouseY < confirmY + 18;
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		boolean left = button == 0;
		boolean right = button == 1;

		if (right && searchBox.isMouseOver(mouseX, mouseY)) {
			searchBox.setValue("");
			lastQuery = "";
			scroll = 0;
			refilter();
			searchBox.setFocused(true);
			addressBox.setFocused(false);
			return true;
		}

		if (addressBox.isFocused()) {
			if (addressBox.mouseClicked(mouseX, mouseY, button))
				return true;
			addressBox.setFocused(false);
		}

		if (left && confirmHovered(mouseX, mouseY)) {
			if (confirm() && minecraft != null && minecraft.player != null)
				minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 1f, 1f);
			return true;
		}

		int orderIndex = hoveredOrder(mouseX, mouseY);
		int catalogIndex = hoveredIndex(mouseX, mouseY);
		if ((left || right) && (orderIndex >= 0 || catalogIndex >= 0)) {
			searchBox.setFocused(false);
			addressBox.setFocused(false);
			StockLine line = orderIndex >= 0 ? order.get(orderIndex) : shown.get(catalogIndex);
			int transfer = hasShiftDown() ? line.stack.getMaxStackSize() : hasControlDown() ? 10 : 1;
			adjust(line, transfer, right || orderIndex >= 0, stockOf(line.stack));
			return true;
		}

		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (addressBox.mouseScrolled(mouseX, mouseY, scrollX, scrollY))
			return true;
		if (searchBox.mouseScrolled(mouseX, mouseY, scrollX, scrollY))
			return true;

		int orderIndex = hoveredOrder(mouseX, mouseY);
		int catalogIndex = hoveredIndex(mouseX, mouseY);
		boolean catalog = catalogIndex >= 0 && remaining(shown.get(catalogIndex)) > 0;
		if (orderIndex < 0 && (!catalog || (!hasShiftDown() && maxScroll() > 0))) {
			int next = Mth.clamp(scroll - (int) Math.signum(scrollY), 0, maxScroll());
			if (next != scroll)
				scroll = next;
			return true;
		}

		StockLine line = orderIndex >= 0 ? order.get(orderIndex) : shown.get(catalogIndex);
		int transfer = Mth.ceil(Math.abs(scrollY)) * (hasControlDown() ? 10 : 1);
		adjust(line, transfer, scrollY < 0, stockOf(line.stack));
		return true;
	}

	private void adjust(StockLine source, int transfer, boolean remove, int available) {
		if (source.stack.isEmpty() || transfer <= 0)
			return;
		StockLine existing = orderFor(source.stack);
		if (existing == null) {
			if (order.size() >= COLS || remove || available <= 0)
				return;
			existing = new StockLine(source.stack.copyWithCount(1), 0);
			order.add(existing);
			blip(true);
		}
		int current = existing.count;
		if (remove) {
			existing.count = current - transfer;
			if (existing.count <= 0) {
				order.remove(existing);
				blip(false);
			}
			return;
		}
		int cap = available >= BigItemStack.INF ? Integer.MAX_VALUE : available;
		int next = Math.min(cap, current + transfer);
		if (next <= 0) {
			order.remove(existing);
			return;
		}
		existing.count = next;
	}

	private boolean confirm() {
		if (waitTicks > 0 || order.isEmpty())
			return false;
		token++;
		inflight = copyOrder(order);
		String address = addressBox.getValue().trim();
		PacketDistributor.sendToServer(new OrderPayload(token, inflight, address));
		waitTicks = 40;
		return true;
	}

	private void clampOrderToStock() {
		order.removeIf(line -> {
			int have = stockOf(line.stack);
			if (have <= 0)
				return true;
			if (have < BigItemStack.INF)
				line.count = Math.min(line.count, have);
			return line.count <= 0;
		});
	}

	private void subtract(List<StockLine> amounts) {
		for (StockLine amount : amounts) {
			StockLine existing = orderFor(amount.stack);
			if (existing == null)
				continue;
			existing.count -= amount.count;
			if (existing.count <= 0)
				order.remove(existing);
		}
	}

	private StockLine orderFor(ItemStack stack) {
		for (StockLine line : order) {
			if (ItemStack.isSameItemSameComponents(line.stack, stack))
				return line;
		}
		return null;
	}

	private int stockOf(ItemStack stack) {
		for (StockLine line : menu.lines) {
			if (ItemStack.isSameItemSameComponents(line.stack, stack))
				return line.count;
		}
		return 0;
	}

	private int remaining(StockLine line) {
		if (line.count >= BigItemStack.INF)
			return line.count;
		StockLine ordered = orderFor(line.stack);
		int used = ordered == null ? 0 : ordered.count;
		return Math.max(0, line.count - used);
	}

	private static List<StockLine> copyOrder(List<StockLine> source) {
		List<StockLine> copy = new ArrayList<>();
		for (StockLine line : source) {
			if (line.stack.isEmpty() || line.count <= 0)
				continue;
			copy.add(new StockLine(line.stack.copyWithCount(1), line.count));
		}
		return copy;
	}

	private void blip(boolean added) {
		if (minecraft == null || minecraft.player == null)
			return;
		minecraft.player.playSound(SoundEvents.WOOL_STEP, 0.75f, added ? 1.2f : 1.8f);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (addressBox.isFocused()) {
			if (keyCode == 256) {
				addressBox.setFocused(false);
				return true;
			}
			return addressBox.keyPressed(keyCode, scanCode, modifiers);
		}
		if (searchBox.isFocused()) {
			if (keyCode == 256) {
				searchBox.setFocused(false);
				return true;
			}
			return searchBox.keyPressed(keyCode, scanCode, modifiers);
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public boolean charTyped(char codePoint, int modifiers) {
		if (addressBox.isFocused() && addressBox.charTyped(codePoint, modifiers))
			return true;
		if (searchBox.charTyped(codePoint, modifiers))
			return true;
		return super.charTyped(codePoint, modifiers);
	}
}
