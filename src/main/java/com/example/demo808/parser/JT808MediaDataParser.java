package com.example.demo808.parser;

import com.example.demo808.message.JT808MediaDataPacket;
import com.example.demo808.util.DecoderUtil;

public class JT808MediaDataParser {

    public static JT808MediaDataPacket parse0801(byte[] body) {

        JT808MediaDataPacket pkt = new JT808MediaDataPacket();
        int idx = 0;

        pkt.setMediaId(DecoderUtil.readDword(body, idx));
        idx += 4;

        pkt.setMediaType(body[idx++] & 0xFF);
        pkt.setMediaFormat(body[idx++] & 0xFF);
        pkt.setEventCode(body[idx++] & 0xFF);
        pkt.setChannelId(body[idx++] & 0xFF);

        pkt.setPacketNo(DecoderUtil.readWord(body, idx));
        idx += 2;

        pkt.setTotalPackets(DecoderUtil.readWord(body, idx));
        idx += 2;

        byte[] data = new byte[body.length - idx];
        System.arraycopy(body, idx, data, 0, data.length);
        pkt.setData(data);

        return pkt;
    }
}
