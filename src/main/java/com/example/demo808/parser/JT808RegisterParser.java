package com.example.demo808.parser;

import com.example.demo808.message.JT808RegisterMessage;
import com.example.demo808.util.DecoderUtil;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class JT808RegisterParser {

    private static final Charset GBK = Charset.forName("GBK");

    public static JT808RegisterMessage parse0100(byte[] body) {
        JT808RegisterMessage m = new JT808RegisterMessage();

        int idx = 0;
        m.setProvinceId(DecoderUtil.readWord(body, idx)); idx += 2;
        m.setCityId(DecoderUtil.readWord(body, idx));     idx += 2;

        m.setManufacturerId(readFixedString(body, idx, 5, StandardCharsets.US_ASCII)); idx += 5;
        m.setTerminalModel(readFixedString(body, idx, 20, StandardCharsets.US_ASCII)); idx += 20;
        m.setTerminalSn(readFixedString(body, idx, 7, StandardCharsets.US_ASCII));     idx += 7;

        m.setPlateColor(body[idx] & 0xFF); idx += 1;

        if (idx < body.length) {
            byte[] plateBytes = Arrays.copyOfRange(body, idx, body.length);
            m.setPlateNo(new String(plateBytes, GBK).trim());
        } else {
            m.setPlateNo("");
        }

        return m;
    }

    private static String readFixedString(byte[] body, int offset, int len, Charset cs) {
        byte[] b = Arrays.copyOfRange(body, offset, offset + len);
        return new String(b, cs).trim();
    }
}
