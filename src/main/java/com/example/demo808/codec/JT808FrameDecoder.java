package com.example.demo808.codec;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;

import java.util.List;

public class JT808FrameDecoder extends ByteToMessageDecoder {

    private static final byte DELIMITER = 0x7E;

    // （拆包 / 校验 / 反转义）
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) {

        while (true) {
            int start = in.indexOf(in.readerIndex(), in.writerIndex(), DELIMITER);
            if (start < 0) {
                return;
            }

            int end = in.indexOf(start + 1, in.writerIndex(), DELIMITER);
            if (end < 0) {
                return;
            }

            ByteBuf frame = in.retainedSlice(start, end - start + 1);
            in.readerIndex(end + 1);
            out.add(frame);
        }
    }
}
