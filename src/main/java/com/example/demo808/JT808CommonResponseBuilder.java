package com.example.demo808;

import java.io.ByteArrayOutputStream;
import java.util.concurrent.atomic.AtomicInteger;

public class JT808CommonResponseBuilder {

    private static final AtomicInteger FLOW_ID = new AtomicInteger(1);

    /**
     * 0x8001 通用应答
     */
    public static byte[] build8001(
            String terminalId,
            int replyFlowId,
            int replyMsgId,
            int result
    ) {

        ByteArrayOutputStream body = new ByteArrayOutputStream();

        // 应答流水号
        body.write((replyFlowId >> 8) & 0xFF);
        body.write(replyFlowId & 0xFF);

        // 应答消息ID
        body.write((replyMsgId >> 8) & 0xFF);
        body.write(replyMsgId & 0xFF);

        // 结果
        body.write(result & 0xFF);

        return JT808ResponseBuilder.buildMessage(
                0x8001,
                terminalId,
                replyFlowId,
                body.toByteArray()
        );
    }

}
