package dev.luckysugar.stockterminal;

import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;

public record TerminalLink(UUID frequency) {
	public static final Codec<TerminalLink> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		UUIDUtil.CODEC.fieldOf("frequency").forGetter(TerminalLink::frequency)
	).apply(instance, TerminalLink::new));

	public static final StreamCodec<ByteBuf, TerminalLink> STREAM_CODEC = StreamCodec.composite(
		UUIDUtil.STREAM_CODEC, TerminalLink::frequency,
		TerminalLink::new
	);
}
