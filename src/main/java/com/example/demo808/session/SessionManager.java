package com.example.demo808.session;

import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {

    private static final ConcurrentHashMap<String, TerminalSession> SESSION_MAP = new ConcurrentHashMap<>();

    public static TerminalSession get(String terminalId) {
        return SESSION_MAP.get(terminalId);
    }

    public static void put(TerminalSession session) {
        SESSION_MAP.put(session.getTerminalId(), session);
    }

    public static void remove(String terminalId) {
        SESSION_MAP.remove(terminalId);
    }
}
