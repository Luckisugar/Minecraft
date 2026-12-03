package dev.luckysugar.stockterminal.network;

import dev.luckysugar.stockterminal.ParcelPressMenu;
import dev.luckysugar.stockterminal.StockTerminalMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ParcelPressPayload(boolean pack, String address) implements CustomPacketPayload {
	public static final Type<ParcelPressPayload> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(StockTerminalMod.MOD_ID, "parcel"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ParcelPressPayload> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.BOOL, ParcelPressPayload::pack,
		ByteBufCodecs.stringUtf8(128), ParcelPressPayload::address,
		ParcelPressPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(ParcelPressPayload payload, IPayloadContext context) {
		context.enqueueWork(() -> {
			if (!(context.player() instanceof ServerPlayer player))
				return;
			if (!(player.containerMenu instanceof ParcelPressMenu menu))
				return;
			if (payload.pack())
				menu.pack(player, payload.address());
			else
				menu.unpack(player);
		});
	}
}
