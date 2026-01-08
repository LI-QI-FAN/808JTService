package com.example.demo808.parser;

import com.example.demo808.message.JT808Location;
import com.example.demo808.util.DecoderUtil;

import java.util.HashMap;
import java.util.Map;

public class JT808LocationParser {

    public static JT808Location parse0200(byte[] body) {
        if (body == null || body.length < 28) {
            throw new IllegalArgumentException("0200 body length invalid: " + (body == null ? 0 : body.length));
        }

        JT808Location loc = new JT808Location();
        int idx = 0;

        // 1 报警标志
        loc.setAlarmFlag(DecoderUtil.readDword(body, idx));
        idx += 4;

        // 2 状态
        loc.setStatus(DecoderUtil.readDword(body, idx));
        idx += 4;

        // 3 纬度 / 经度（1e6）
        long lat = DecoderUtil.readDword(body, idx); idx += 4;
        long lon = DecoderUtil.readDword(body, idx); idx += 4;
        loc.setLatitude(lat / 1_000_000.0);
        loc.setLongitude(lon / 1_000_000.0);

        // 4 高程
        loc.setAltitude(DecoderUtil.readWord(body, idx));
        idx += 2;

        // 5 速度（0.1km/h）
        int speed = DecoderUtil.readWord(body, idx);
        loc.setSpeed(speed / 10.0);
        idx += 2;

        // 6 方向
        loc.setDirection(DecoderUtil.readWord(body, idx));
        idx += 2;

        // 7 时间 BCD[6]
        loc.setTime(DecoderUtil.readBcdTime(body, idx));
        idx += 6;

        // 8 附加信息 TLV
        Map<Integer, byte[]> extras = new HashMap<>();
        while (idx < body.length) {
            int id = body[idx++] & 0xFF;
            int len = body[idx++] & 0xFF;
            byte[] value = new byte[len];
            System.arraycopy(body, idx, value, 0, len);
            idx += len;
            extras.put(id, value);
        }
        loc.setExtraItems(extras);

        return loc;
    }
}
