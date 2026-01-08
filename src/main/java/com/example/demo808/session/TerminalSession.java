package com.example.demo808.session;

import io.netty.channel.Channel;
import lombok.Data;

@Data
public class TerminalSession {

    private String terminalId;
    private String authCode;
    private boolean authenticated;
    private Channel channel;
    private long lastActiveTime;

}
