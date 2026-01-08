package com.example.demo808.util;

public class JT808AlarmUtil {

    public static boolean emergency(long alarm) {
        return (alarm & 0x00000001L) != 0;
    }

    public static boolean overspeed(long alarm) {
        return (alarm & 0x00000002L) != 0;
    }

    public static boolean fatigue(long alarm) {
        return (alarm & 0x00000004L) != 0;
    }
}

