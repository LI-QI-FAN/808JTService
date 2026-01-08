package com.example.demo808;

public class JT808StatusUtil {

    public static boolean accOn(long status) {
        return (status & 0x00000001L) != 0;
    }

    public static boolean located(long status) {
        return (status & 0x00000002L) != 0;
    }

    public static boolean southLat(long status) {
        return (status & 0x00000004L) != 0;
    }

    public static boolean westLng(long status) {
        return (status & 0x00000008L) != 0;
    }
}
