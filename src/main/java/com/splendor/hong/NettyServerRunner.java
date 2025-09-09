package com.splendor.hong;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.splendor.hong.websocket.WebSocketChannelInitializer;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class NettyServerRunner implements CommandLineRunner{

    private final WebSocketChannelInitializer webSocketChannelInitializer;

    /**
     * Spring Boot 애플리케이션이 시작된 후 자동으로 실행될 메서드
     */
    @Override
    public void run(String... args) throws Exception {
        // EventLoopGroup은 I/O 작업을 처리하는 스레드 풀입니다.
        EventLoopGroup bossGroup = new NioEventLoopGroup(1); // 클라이언트 연결 요청을 수신하는 스레드
        EventLoopGroup workerGroup = new NioEventLoopGroup(); // 연결된 클라이언트의 소켓 I/O를 처리하는 스레드

        try {
            // 서버 설정을 도와주는 Netty의 헬퍼 클래스입니다.
            ServerBootstrap b = new ServerBootstrap();
            b.group(bossGroup, workerGroup)
             .channel(NioServerSocketChannel.class)      // 서버 소켓 채널로 NIO 방식을 사용합니다.
             .childHandler(webSocketChannelInitializer); // ◀ 핵심: 클라이언트 소켓의 파이프라인 설정을 우리가 만든 클래스로 지정합니다.

            // HTTP 서버(8080)와 다른 8081 포트를 사용하도록 설정합니다.
            Channel ch = b.bind(8081).sync().channel();
            
            System.out.println("✅ Netty WebSocket server started on port 8081.");
            
            // 서버 채널이 닫힐 때까지 대기합니다.
            ch.closeFuture().sync();
        } finally {
            // 자원을 우아하게 해제합니다.
            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();
        }
    }
}
