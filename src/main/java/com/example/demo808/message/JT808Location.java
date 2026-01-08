package com.example.demo808.message;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class JT808Location {

    private long alarmFlag;
    private long status;

    private double latitude;   // 度
    private double longitude;  // 度

    private int altitude;      // 米m
    private double speed;      // km/h
    private int direction;     // 0-359

    private LocalDateTime time; // "20YY-MM-DD HH:mm:ss" 或原始 YYMMDDhhmmss

    /** 附加信息 */
    private Map<Integer, byte[]> extraItems; // 附加信息 TLV

}
