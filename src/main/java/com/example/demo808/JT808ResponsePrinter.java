package com.example.demo808;

import com.example.demo808.message.JT808Location;
import com.example.demo808.util.JT808AlarmUtil;

public class JT808ResponsePrinter {


    public static void print0200(String terminalId, JT808Location loc) {

        System.out.println("========== JT/T808 0200 ==========");
        System.out.println("TerminalId : " + terminalId);
        System.out.println("Time       : " + loc.getTime());
        System.out.println("Located    : " + JT808StatusUtil.located(loc.getStatus()));
        System.out.println("ACC        : " + (JT808StatusUtil.accOn(loc.getStatus()) ? "ON" : "OFF"));

        System.out.printf("Latitude   : %.6f%n", loc.getLatitude());
        System.out.printf("Longitude  : %.6f%n", loc.getLongitude());

        System.out.println("Speed      : " + loc.getSpeed() + " km/h");
        System.out.println("Direction     : " + loc.getDirection());
        System.out.println("Altitude   : " + loc.getAltitude() + " m");

        System.out.println("Alarm SOS  : " + JT808AlarmUtil.emergency(loc.getAlarmFlag()));
        System.out.println("Alarm OSPD : " + JT808AlarmUtil.overspeed(loc.getAlarmFlag()));

        if (!loc.getExtraItems().isEmpty()) {
            System.out.println("Extras     :");
            loc.getExtraItems().forEach((k, v) ->
                    System.out.println("  0x" + Integer.toHexString(k) + " -> " + bytesToHex(v))
            );
        }
        System.out.println("=================================\n");
    }

    private static String bytesToHex(byte[] data) {
        StringBuilder sb = new StringBuilder();
        for (byte b : data) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString().trim();
    }


}
