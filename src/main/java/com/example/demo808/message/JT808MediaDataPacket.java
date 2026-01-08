package com.example.demo808.message;

import lombok.Data;

@Data
public class JT808MediaDataPacket {

    private long mediaId;
    private int mediaType;
    private int mediaFormat;
    private int eventCode;
    private int channelId;

    private int packetNo;
    private int totalPackets;

    private byte[] data;
}
