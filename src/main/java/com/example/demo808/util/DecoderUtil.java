package com.example.demo808.util;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.Arrays;

public class DecoderUtil {

    public static long readDword(byte[] data, int idx) {
        return ((long)(data[idx] & 0xFF) << 24)
                | ((long)(data[idx + 1] & 0xFF) << 16)
                | ((long)(data[idx + 2] & 0xFF) << 8)
                | ((long)(data[idx + 3] & 0xFF));
    }

    public static int readWord(byte[] data, int idx) {
        return ((data[idx] & 0xFF) << 8) | (data[idx + 1] & 0xFF);
    }

    public static LocalDateTime readBcdTime(byte[] data, int idx) {
        // YYMMDDhhmmss
        String yy = bcd2(data[idx]);
        String MM = bcd2(data[idx + 1]);
        String dd = bcd2(data[idx + 2]);
        String hh = bcd2(data[idx + 3]);
        String mm = bcd2(data[idx + 4]);
        String ss = bcd2(data[idx + 5]);

        // 你也可以按需要改成 LocalDateTime
        return LocalDateTime.of(Integer.parseInt(yy), Integer.parseInt(MM), Integer.parseInt(dd), Integer.parseInt(hh), Integer.parseInt(mm), Integer.parseInt(ss));
    }

    public static String parseBcdTime(byte[] data, int idx) {
        // YYMMDDhhmmss
        String yy = bcd2(data[idx]);
        String MM = bcd2(data[idx + 1]);
        String dd = bcd2(data[idx + 2]);
        String hh = bcd2(data[idx + 3]);
        String mm = bcd2(data[idx + 4]);
        String ss = bcd2(data[idx + 5]);

        // 你也可以按需要改成 LocalDateTime
        return "20" + yy + "-" + MM + "-" + dd + " " + hh + ":" + mm + ":" + ss;
    }

    public static String bcd2(byte b) {
        int high = (b >> 4) & 0x0F;
        int low = b & 0x0F;
        return "" + high + low;
    }

    public static byte[] remove7E(byte[] data) {
        if (data[0] == 0x7E && data[data.length - 1] == 0x7E) {
            return Arrays.copyOfRange(data, 1, data.length - 1);
        }
        return data;
    }

    public static byte[] unescape(byte[] data) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int i = 0; i < data.length; i++) {
            if (data[i] == 0x7D) {
                if (data[i + 1] == 0x01) {
                    out.write(0x7D);
                    i++;
                } else if (data[i + 1] == 0x02) {
                    out.write(0x7E);
                    i++;
                }
            } else {
                out.write(data[i]);
            }
        }
        return out.toByteArray();
    }

    public static String parseBcd(byte[] data, int index, int len) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) {
            int v = data[index + i];
            sb.append((v >> 4) & 0x0F);
            sb.append(v & 0x0F);
        }
        return sb.toString();
    }

}
