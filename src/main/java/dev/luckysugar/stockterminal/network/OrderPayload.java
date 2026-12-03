package dev.luckysugar.stockterminal.network;

import java.util.ArrayList;
import java.util.List;

import dev.luckysugar.stockterminal.StockLine;
import dev.luckysugar.stockterminal.StockPull;
import dev.luckysugar.stockterminal.StockTerminalMenu;
import dev.luckysugar.stockterminal.StockTerminalMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record OrderPayload(int token, List<StockLine> lines, String address) implements CustomPacketPayload {
	public static final Type<OrderPayload> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(StockTerminalMod.MOD_ID, "order"));

	public static final StreamCodec<RegistryFriendlyByteBuf, OrderPayload> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT, OrderPayload::token,
		ByteBufCodecs.collection(ArrayList::new, SnapshotPayload.LINE_CODEC, 9), OrderPayload::lines,
		ByteBufCodecs.stringUtf8(32), OrderPayload::address,
		OrderPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(OrderPayload payload, IPayloadContext context) {
		context.enqueueWork(() -> {
			if (!(context.player() instanceof ServerPlayer player))
				return;
			if (!(player.containerMenu instanceof StockTerminalMenu menu))
				return;
			String address = payload.address == null ? "" : payload.address.trim();
			List<StockLine> taken;
			boolean sent = false;
			if (address.isEmpty())
				taken = StockPull.pullOrder(player, menu.frequency, payload.lines);
			else {
				taken = StockPull.send(player, menu.frequency, payload.lines, address);
				sent = !taken.isEmpty();
			}
			menu.pushNow(player);
			PacketDistributor.sendToPlayer(player, new OrderResultPayload(payload.token, sent, taken));
		});
	}
}
