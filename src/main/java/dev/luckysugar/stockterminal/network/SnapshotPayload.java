package dev.luckysugar.stockterminal.network;

import java.util.ArrayList;
import java.util.List;

import dev.luckysugar.stockterminal.StockLine;
import dev.luckysugar.stockterminal.StockTerminalMenu;
import dev.luckysugar.stockterminal.StockTerminalMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SnapshotPayload(List<StockLine> lines) implements CustomPacketPayload {
	public static final Type<SnapshotPayload> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(StockTerminalMod.MOD_ID, "snapshot"));

	public static final StreamCodec<RegistryFriendlyByteBuf, StockLine> LINE_CODEC = StreamCodec.composite(
		ItemStack.STREAM_CODEC, line -> line.stack,
		ByteBufCodecs.VAR_INT, line -> line.count,
		StockLine::new
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, SnapshotPayload> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.collection(ArrayList::new, LINE_CODEC), SnapshotPayload::lines,
		SnapshotPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(SnapshotPayload payload, IPayloadContext context) {
		context.enqueueWork(() -> {
			if (context.player().containerMenu instanceof StockTerminalMenu menu)
				menu.replace(payload.lines);
			dev.luckysugar.stockterminal.client.StockTerminalClient.accept(payload.lines);
		});
	}
}
