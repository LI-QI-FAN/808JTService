package com.example.demo808.util;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public class JT808CodecUtil {

    public static byte[] bcd(String str, int len) {
        if (str.length() % 2 != 0) {
            str = "0" + str;
        }
        byte[] result = new byte[len];
        byte[] bytes = str.getBytes(StandardCharsets.US_ASCII);
        for (int i = 0; i < len; i++) {
            int high = bytes[i * 2] - '0';
            int low = bytes[i * 2 + 1] - '0';
            result[i] = (byte) ((high << 4) | low);
        }
        return result;
    }

    /** 校验码 XOR */
    public static byte xor(byte[] data) {
        byte cs = 0;
        for (byte b : data) {
            cs ^= b;
        }
        return cs;
    }

    /** 转义 */
    public static byte[] escape(byte[] data) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte b : data) {
            if (b == 0x7E) {
                out.write(0x7D);
                out.write(0x02);
            } else if (b == 0x7D) {
                out.write(0x7D);
                out.write(0x01);
            } else {
                out.write(b);
            }
        }
        return out.toByteArray();
    }
}
