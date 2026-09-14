package com.example.demo808.codec;

import com.example.demo808.message.JT808Message;
import com.example.demo808.util.DecoderUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;

import java.util.Arrays;
import java.util.List;

public class JT808MessageDecoder extends MessageToMessageDecoder<ByteBuf> {

    // （解析消息头 + body）
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf frame, List<Object> out) {

        byte[] raw = new byte[frame.readableBytes()];

        frame.getBytes(frame.readerIndex(), raw); // 不移动 readerIndex
        System.out.println("[JT808 RAW] len=" + raw.length + " hex=" + toHex(raw));

        frame.readBytes(raw);

        // 1. 去 7E
        byte[] no7e = DecoderUtil.remove7E(raw);

        // 2. 反转义
        byte[] data = DecoderUtil.unescape(no7e);

        int index = 0;

        // 3. 消息ID
        int msgId = DecoderUtil.readWord(data, index);
        index += 2;

        // 4. 消息体属性
        int msgBodyProps = DecoderUtil.readWord(data, index);
        int bodyLen = msgBodyProps & 0x03FF;
        boolean hasSubPkg = ((msgBodyProps >> 13) & 0x01) == 1;
        index += 2;

        // 5. 终端手机号（BCD，6字节）
        String terminalId = DecoderUtil.parseBcd(data, index, 6);
        index += 6;

        // 6. 流水号
        int flowId = DecoderUtil.readWord(data, index);
        index += 2;

        // 7. 分包处理（这里只跳过，不合包）
        if (hasSubPkg) {
            index += 4;
        }

        // 8. 消息体
        byte[] body = Arrays.copyOfRange(data, index, index + bodyLen);

        JT808Message msg = new JT808Message();
        msg.setMsgId(msgId);
        msg.setFlowId(flowId);
        msg.setTerminalId(terminalId);
        msg.setBody(body);

        out.add(msg);
    }


    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 3);
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString().trim();
    }

}
