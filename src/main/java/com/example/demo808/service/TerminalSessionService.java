package com.example.demo808.service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TerminalSessionService {

    // terminalId -> authCode
    private static final Map<String, String> AUTH_MAP = new ConcurrentHashMap<>();

    /** 注册成功后调用 */
    public static String generateAuthCode(String terminalId) {
        String authCode = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16);

        AUTH_MAP.put(terminalId, authCode);
        return authCode;
    }

    /** 0102 鉴权时调用 */
    public static boolean check(String terminalId, String authCode) {
        String saved = AUTH_MAP.get(terminalId);
        return saved != null && saved.equals(authCode);
    }
}
