package com.example.demo808.parser;

import java.nio.charset.StandardCharsets;

public class JT808AuthParser {

    public static String parse0102(byte[] body) {
        if (body == null || body.length == 0) {
            return "";
        }
        return new String(body, StandardCharsets.US_ASCII).trim();
    }
}
