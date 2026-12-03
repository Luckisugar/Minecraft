package dev.luckysugar.stockterminal.network;

import dev.luckysugar.stockterminal.CurioStacks;
import dev.luckysugar.stockterminal.ParcelPressItem;
import dev.luckysugar.stockterminal.StockTerminalMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record OpenParcelPayload(int slot, String curio, int index) implements CustomPacketPayload {
	public static final Type<OpenParcelPayload> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(StockTerminalMod.MOD_ID, "open_parcel"));

	public static final StreamCodec<RegistryFriendlyByteBuf, OpenParcelPayload> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT, OpenParcelPayload::slot,
		ByteBufCodecs.stringUtf8(64), OpenParcelPayload::curio,
		ByteBufCodecs.VAR_INT, OpenParcelPayload::index,
		OpenParcelPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(OpenParcelPayload payload, IPayloadContext context) {
		context.enqueueWork(() -> {
			if (!(context.player() instanceof ServerPlayer player))
				return;
			ItemStack stack = CurioStacks.resolve(player, payload.slot(), payload.curio(), payload.index());
			if (!(stack.getItem() instanceof ParcelPressItem))
				return;
			int slot = payload.slot() >= 0 ? payload.slot() : -1;
			String curio = slot >= 0 ? "" : payload.curio();
			int index = slot >= 0 ? 0 : payload.index();
			ParcelPressItem.open(player, slot, curio, index);
		});
	}
}
