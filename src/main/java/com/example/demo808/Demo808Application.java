package com.example.demo808;

import com.example.demo808.codec.JT808FrameDecoder;
import com.example.demo808.codec.JT808MessageDecoder;
import com.example.demo808.handler.JT808Handler;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Demo808Application {

	public static void main(String[] args) throws InterruptedException {
		ServerBootstrap bootstrap = new ServerBootstrap();
		EventLoopGroup boss = new NioEventLoopGroup(1);
		EventLoopGroup worker = new NioEventLoopGroup();

		bootstrap.group(boss, worker)
				.channel(NioServerSocketChannel.class)
				.childHandler(new ChannelInitializer<SocketChannel>() {
					@Override
					protected void initChannel(SocketChannel ch) {
						ch.pipeline().addLast(new JT808FrameDecoder()); // 拆包 + 7E 定界
						ch.pipeline().addLast(new JT808MessageDecoder()); // 反转义 + 解析
						ch.pipeline().addLast(new JT808Handler()); // 业务处理
					}
				});

		ChannelFuture future = bootstrap.bind(6608).sync();
		System.out.println("JT808 server started at port 6608");
		future.channel().closeFuture().sync();
	}

}
