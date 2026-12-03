package dev.luckysugar.stockterminal.network;

import dev.luckysugar.stockterminal.CurioStacks;
import dev.luckysugar.stockterminal.StockTerminalItem;
import dev.luckysugar.stockterminal.StockTerminalMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record OpenTerminalPayload(int slot, String curio, int index) implements CustomPacketPayload {
	public static final Type<OpenTerminalPayload> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(StockTerminalMod.MOD_ID, "open"));

	public static final StreamCodec<RegistryFriendlyByteBuf, OpenTerminalPayload> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT, OpenTerminalPayload::slot,
		ByteBufCodecs.stringUtf8(64), OpenTerminalPayload::curio,
		ByteBufCodecs.VAR_INT, OpenTerminalPayload::index,
		OpenTerminalPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(OpenTerminalPayload payload, IPayloadContext context) {
		context.enqueueWork(() -> {
			if (!(context.player() instanceof ServerPlayer player))
				return;
			ItemStack stack = CurioStacks.resolve(player, payload.slot(), payload.curio(), payload.index());
			if (!(stack.getItem() instanceof StockTerminalItem))
				return;
			StockTerminalItem.open(player, stack);
		});
	}
}
