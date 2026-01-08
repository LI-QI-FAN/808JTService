package com.example.demo808;

import com.example.demo808.util.JT808CodecUtil;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

public class JT808ResponseBuilder {

    private static final AtomicInteger FLOW_ID = new AtomicInteger(1);

    // 0x0102 终端注册，终端注册应答
    /**
     * 0x8100 终端注册应答
     *
     * @param terminalId 终端手机号（你 JT808Message.getTerminalId() 的字符串）
     * @param terminalFlowId 终端发来的 0100 流水号
     * @param result 0=成功，1=车辆已注册，2=数据库中无车辆，3=终端已注册，4=数据库中无终端
     * @param authCode 成功时下发的鉴权码（ASCII）
     */
    public static byte[] build8100(String terminalId, int terminalFlowId, int result, String authCode) {
        // 1) body
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.write((terminalFlowId >> 8) & 0xFF);
        body.write(terminalFlowId & 0xFF);
        body.write(result & 0xFF);

        if (result == 0 && authCode != null && !authCode.isEmpty()) {
            byte[] ac = authCode.getBytes(StandardCharsets.US_ASCII);
            body.writeBytes(ac);
        }

        return buildMessage(0x8100, terminalId, terminalFlowId, body.toByteArray());
    }


    /**
     * 通用组包：消息头 + 消息体 + 校验 + 转义 + 7E
     *
     * header:
     *  msgId(2) + props(2) + terminalId(6 BCD) + flowId(2)  [不含分包字段]
     */
    public static byte[] buildMessage(int msgId, String terminalId, int flowId, byte[] body) {
        try {
            int bodyLen = body == null ? 0 : body.length;
            int props = bodyLen & 0x03FF; // 低10位：消息体长度；本demo不做分包/加密

            ByteArrayOutputStream headerAndBody = new ByteArrayOutputStream();

            // msgId
            headerAndBody.write((msgId >> 8) & 0xFF);
            headerAndBody.write(msgId & 0xFF);

            // props
            headerAndBody.write((props >> 8) & 0xFF);
            headerAndBody.write(props & 0xFF);

            // terminalId BCD(6)
            headerAndBody.writeBytes(JT808CodecUtil.bcd(terminalId, 6));

            // flowId（平台流水号；demo里直接用终端流水号即可）
            headerAndBody.write((flowId >> 8) & 0xFF);
            headerAndBody.write(flowId & 0xFF);

            // body
            if (bodyLen > 0) {
                headerAndBody.writeBytes(body);
            }

            byte[] raw = headerAndBody.toByteArray();

            // checksum XOR（从消息头到消息体）
            byte cs = JT808CodecUtil.xor(raw);

            // raw + cs
            ByteArrayOutputStream withCs = new ByteArrayOutputStream();
            withCs.writeBytes(raw);
            withCs.write(cs);

            // escape
            byte[] escaped = JT808CodecUtil.escape(withCs.toByteArray());

            // 7E + escaped + 7E
            ByteArrayOutputStream packet = new ByteArrayOutputStream();
            packet.write(0x7E);
            packet.writeBytes(escaped);
            packet.write(0x7E);

            return packet.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("buildMessage failed", e);
        }
    }

}
