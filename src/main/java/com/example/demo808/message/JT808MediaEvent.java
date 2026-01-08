package com.example.demo808.message;

import lombok.Data;

@Data
public class JT808MediaEvent {

    private long mediaId;        // DWORD
    private int mediaType;       // 0=图片 1=音频 2=视频
    private int mediaFormat;     // JPEG / MP3 / MP4...
    private int eventCode;       // 事件类型
    private int channelId;       // 通道号

    private JT808Location location; // 发生时的定位
}
