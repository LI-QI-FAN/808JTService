package com.example.demo808.message;

import lombok.Data;

@Data
public class JT808CommonAck {
    private int msgId;
    private int flowId;
    private String terminalId;
    private byte[] body;
}
