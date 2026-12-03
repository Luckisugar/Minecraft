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

public record ParcelAddressEditPayload(String address) implements CustomPacketPayload {
	public static final Type<ParcelAddressEditPayload> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(StockTerminalMod.MOD_ID, "parcel_address_edit"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ParcelAddressEditPayload> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.stringUtf8(128), ParcelAddressEditPayload::address,
		ParcelAddressEditPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(ParcelAddressEditPayload payload, IPayloadContext context) {
		context.enqueueWork(() -> {
			if (!(context.player() instanceof ServerPlayer player))
				return;
			if (!(player.containerMenu instanceof ParcelPressMenu menu))
				return;
			menu.remember(player, payload.address());
		});
	}
}
