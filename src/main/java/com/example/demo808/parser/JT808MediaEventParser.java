package com.example.demo808.parser;

import com.example.demo808.message.JT808Location;
import com.example.demo808.message.JT808MediaEvent;
import com.example.demo808.util.DecoderUtil;

import java.util.Arrays;

public class JT808MediaEventParser {

    public static JT808MediaEvent parse0704(byte[] body) {

        JT808MediaEvent event = new JT808MediaEvent();
        int idx = 0;

        // 1 多媒体ID
        event.setMediaId(DecoderUtil.readDword(body, idx));
        idx += 4;

        // 2 类型
        event.setMediaType(body[idx++] & 0xFF);

        // 3 格式
        event.setMediaFormat(body[idx++] & 0xFF);

        // 4 事件项编码
        event.setEventCode(body[idx++] & 0xFF);

        // 5 通道ID
        event.setChannelId(body[idx++] & 0xFF);

        // 6 位置信息（28字节，和0200一样）
        byte[] locBytes = Arrays.copyOfRange(body, idx, idx + 28);
        JT808Location location = JT808LocationParser.parse0200(locBytes);
        event.setLocation(location);

        return event;
    }
}
