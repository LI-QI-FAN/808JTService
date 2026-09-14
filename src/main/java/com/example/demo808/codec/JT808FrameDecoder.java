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

        System.out.println("JT808FrameDecoder decode");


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

            // 打印这一帧的十六进制数据
            System.out.println("收到完整JT808帧: " + byteBufToHex(frame));

            in.readerIndex(end + 1);
            out.add(frame);
        }
    }

    private String byteBufToHex(ByteBuf buf) {
        StringBuilder sb = new StringBuilder();
        for (int i = buf.readerIndex(); i < buf.writerIndex(); i++) {
            sb.append(String.format("%02X ", buf.getByte(i)));
        }
        return sb.toString().trim();
    }
}
