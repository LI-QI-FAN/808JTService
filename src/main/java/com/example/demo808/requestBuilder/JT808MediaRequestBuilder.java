package com.example.demo808.requestBuilder;

import com.example.demo808.JT808ResponseBuilder;

import java.io.ByteArrayOutputStream;

public class JT808MediaRequestBuilder {

    /**
     * 8800 多媒体数据上传指令
     */
    public static byte[] build8800(
            String terminalId,
            int flowId,
            long mediaId,
            int mediaType,
            int channelId,
            int eventCode
    ) {

        ByteArrayOutputStream body = new ByteArrayOutputStream();

        // mediaId DWORD
        body.write((int) (mediaId >> 24) & 0xFF);
        body.write((int) (mediaId >> 16) & 0xFF);
        body.write((int) (mediaId >> 8) & 0xFF);
        body.write((int) mediaId & 0xFF);

        body.write(mediaType & 0xFF);
        body.write(channelId & 0xFF);
        body.write(eventCode & 0xFF);

        // 开始时间 BCD[6]（demo 全 0）
        for (int i = 0; i < 6; i++) body.write(0x00);
        // 结束时间 BCD[6]
        for (int i = 0; i < 6; i++) body.write(0x00);

        return JT808ResponseBuilder.buildMessage(
                0x8800,
                terminalId,
                flowId,
                body.toByteArray()
        );
    }
}
