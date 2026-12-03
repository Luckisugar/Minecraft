package dev.luckysugar.stockterminal.network;

import java.util.ArrayList;
import java.util.List;

import dev.luckysugar.stockterminal.StockLine;
import dev.luckysugar.stockterminal.StockTerminalMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record OrderResultPayload(int token, boolean sent, List<StockLine> taken) implements CustomPacketPayload {
	public static final Type<OrderResultPayload> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(StockTerminalMod.MOD_ID, "order_result"));

	public static final StreamCodec<RegistryFriendlyByteBuf, OrderResultPayload> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT, OrderResultPayload::token,
		ByteBufCodecs.BOOL, OrderResultPayload::sent,
		ByteBufCodecs.collection(ArrayList::new, SnapshotPayload.LINE_CODEC, 9), OrderResultPayload::taken,
		OrderResultPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(OrderResultPayload payload, IPayloadContext context) {
		context.enqueueWork(() -> dev.luckysugar.stockterminal.client.StockTerminalClient.apply(
			payload.token, payload.sent, payload.taken));
	}
}
