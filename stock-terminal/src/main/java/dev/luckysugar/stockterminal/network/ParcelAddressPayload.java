package dev.luckysugar.stockterminal.network;

import dev.luckysugar.stockterminal.StockTerminalMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ParcelAddressPayload(String address) implements CustomPacketPayload {
	public static final Type<ParcelAddressPayload> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(StockTerminalMod.MOD_ID, "parcel_address"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ParcelAddressPayload> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.stringUtf8(128), ParcelAddressPayload::address,
		ParcelAddressPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(ParcelAddressPayload payload, IPayloadContext context) {
		context.enqueueWork(() -> dev.luckysugar.stockterminal.client.StockTerminalClient.parcelAddress(payload.address()));
	}
}
