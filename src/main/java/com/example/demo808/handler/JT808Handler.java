package com.example.demo808.handler;

import com.example.demo808.JT808CommonResponseBuilder;
import com.example.demo808.JT808ResponseBuilder;
import com.example.demo808.JT808ResponsePrinter;
import com.example.demo808.core.MediaFileAssembler;
import com.example.demo808.message.*;
import com.example.demo808.parser.*;
import com.example.demo808.requestBuilder.JT808MediaRequestBuilder;
import com.example.demo808.service.AuthService;
import com.example.demo808.session.SessionManager;
import com.example.demo808.session.TerminalSession;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public class JT808Handler extends SimpleChannelInboundHandler<JT808Message> {

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, JT808Message msg) {

        int msgId = msg.getMsgId();
        System.out.println("此处handler处理的msgId是：" + msgId);
        int flowId = msg.getFlowId();
        String terminalId = msg.getTerminalId();
        byte[] resp;

        switch (msgId) {
            case 0x0002: // 终端心跳
                System.out.println("0002终端心跳");

                TerminalSession s = SessionManager.get(terminalId);

                if (s == null || !s.isAuthenticated()) {
                    System.out.println("未鉴权心跳，忽略：" + terminalId);
                    return;
                }

                s.setLastActiveTime(System.currentTimeMillis());

                byte[] heartbeatAck = JT808CommonResponseBuilder.build8001(
                        terminalId,
                        flowId,
                        0x0002,
                        0
                );
                ctx.writeAndFlush(Unpooled.wrappedBuffer(heartbeatAck));
                break;
            case 0x0100: // 终端注册
                System.out.println("0100终端注册");

                JT808RegisterMessage reg = JT808RegisterParser.parse0100(msg.getBody());
                System.out.println("register=" + reg);

                // 注册成功：生成鉴权码（你已有 AuthService）
                String authCode = AuthService.generateAuthCode(terminalId);
                System.out.println("0100终端注册，平台生成的authCode=" + authCode);

                // 回复 8100
                byte[] resp8100 = JT808ResponseBuilder.build8100(
                        terminalId,
                        flowId,     // 终端0100的流水号，放到8100消息体“应答流水号”里
                        0,          // 0=成功
                        authCode
                );
                ctx.writeAndFlush(Unpooled.wrappedBuffer(resp8100));
                break;
            case 0x0102: // 终端鉴权
                System.out.println("0102终端鉴权");

                String authCode0102 = JT808AuthParser.parse0102(msg.getBody());
                System.out.println("0102终端鉴权，设备传递回来，等着平台校验的authCode=" + authCode0102);

                // 获取 / 创建 session
                TerminalSession session = SessionManager.get(terminalId);
                if (session == null) {
                    session = new TerminalSession();
                    session.setTerminalId(terminalId);
                    session.setChannel(ctx.channel());
                    SessionManager.put(session);
                }

                // 校验鉴权码（你已有 AuthService）
                boolean ok = AuthService.verifyAuthCode(terminalId, authCode0102);

                if (ok) {
                    session.setAuthenticated(true);
                    session.setAuthCode(authCode0102);
                    session.setLastActiveTime(System.currentTimeMillis());
                    System.out.println("鉴权成功：" + terminalId);
                } else {
                    System.out.println("鉴权失败：" + terminalId);
                }

                // 回复 8001
                byte[] resp8001 = JT808CommonResponseBuilder.build8001(
                        terminalId,
                        flowId,
                        0x0102,
                        ok ? 0 : 1
                );
                ctx.writeAndFlush(Unpooled.wrappedBuffer(resp8001));
                break;

            case 0x0200: // 位置信息上报
                System.out.println("0200位置信息上报");

                TerminalSession session0200 = SessionManager.get(terminalId);

                if (session0200 == null || !session0200.isAuthenticated()) {
                    System.out.println("未鉴权位置上报，忽略：" + terminalId);
                    return;
                }


                JT808Location location = JT808LocationParser.parse0200(msg.getBody());
                session0200.setLastActiveTime(System.currentTimeMillis());

                // === 这里就是你以后接数据库 / MQTT / WebSocket 的地方 ===
                System.out.println(
                        "0200定位：" + terminalId +
                                " lat=" + location.getLatitude() +
                                " lon=" + location.getLongitude() +
                                " speed=" + location.getSpeed() +
                                " time=" + location.getTime()
                );
                JT808ResponsePrinter.print0200(terminalId, location);

                // 回复 8001
                byte[] locAck = JT808CommonResponseBuilder.build8001(
                        terminalId,
                        flowId,
                        0x0200,
                        0
                );
                ctx.writeAndFlush(Unpooled.wrappedBuffer(locAck));
                break;

            case 0x0704: // 多媒体事件上传
                System.out.println("0704多媒体事件上传");
                // 终端 → 0704   （我这有一张图片，mediaId=123）
                //平台 → 8001   （收到）
                //平台 → 8800   （请上传 mediaId=123）
                //终端 → 0801   （分包上传图片数据）
                //平台 → 8001   （每包确认）
                TerminalSession session0704 = SessionManager.get(terminalId);

                if (session0704 == null || !session0704.isAuthenticated()) {
                    System.out.println("未鉴权，忽略0704：" + terminalId);
                    return;
                }

                JT808MediaEvent mediaEvent = JT808MediaEventParser.parse0704(msg.getBody());
                session0704.setLastActiveTime(System.currentTimeMillis());

                System.out.println(
                        "0704多媒体事件：" +
                                " terminal=" + terminalId +
                                " mediaId=" + mediaEvent.getMediaId() +
                                " type=" + mediaEvent.getMediaType() +
                                " format=" + mediaEvent.getMediaFormat() +
                                " channel=" + mediaEvent.getChannelId() +
                                " lat=" + mediaEvent.getLocation().getLatitude() +
                                " lon=" + mediaEvent.getLocation().getLongitude()
                );

                // 先回复通用应答
                byte[] mediaAck = JT808CommonResponseBuilder.build8001(
                        terminalId,
                        flowId,
                        0x0704,
                        0
                );
                ctx.writeAndFlush(Unpooled.wrappedBuffer(mediaAck));


                // ===== 平台主动拉图（8800）===== 这里可以等一会再拉流，等机器响应
                byte[] pullMedia = JT808MediaRequestBuilder.build8800(
                        terminalId,
                        flowId + 1,                 // 平台自己的流水号
                        mediaEvent.getMediaId(),
                        mediaEvent.getMediaType(),  // 0=图片
                        mediaEvent.getChannelId(),
                        mediaEvent.getEventCode()
                );
                ctx.writeAndFlush(Unpooled.wrappedBuffer(pullMedia));


                break;

            case 0x0801: // 多媒体数据上传
                System.out.println("0801多媒体数据上传");

                TerminalSession session0801 = SessionManager.get(terminalId);

                if (session0801 == null || !session0801.isAuthenticated()) {
                    System.out.println("未鉴权0801，忽略：" + terminalId);
                    return;
                }

                JT808MediaDataPacket pkt = JT808MediaDataParser.parse0801(msg.getBody());
                session0801.setLastActiveTime(System.currentTimeMillis());

                try {
                    MediaFileAssembler.append(pkt);
                } catch (Exception e) {
                    e.printStackTrace();
                    throw new RuntimeException(e);
                }

                // 每包都回复 8001
                byte[] ack0801 = JT808CommonResponseBuilder.build8001(
                        terminalId,
                        flowId,
                        0x0801,
                        0
                );
                ctx.writeAndFlush(Unpooled.wrappedBuffer(ack0801));
                break;


            default:
//                System.out.println("default");
//                System.out.printf("%x%n", msgId);  // 输出: ff（小写）
//                System.out.println("未处理的消息ID: %x" + msgId);
                break;
        }

    }
}