package com.example.demo808.message;

import lombok.Data;

/*
@Data
public class JT808RegisterMessage {
    private int msgId;
    private int flowId;
    private String terminalId;
    private byte[] body;
}
*/

@Data
public class JT808RegisterMessage {
    private int provinceId;        // WORD
    private int cityId;            // WORD
    private String manufacturerId; // 5 bytes
    private String terminalModel;  // 20 bytes
    private String terminalSn;     // 7 bytes（终端ID/终端序列号）
    private int plateColor;        // BYTE
    private String plateNo;        // GBK，剩余字节
}