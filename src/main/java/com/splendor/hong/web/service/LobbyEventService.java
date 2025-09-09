package com.splendor.hong.web.service;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import com.splendor.event.PlayerJoinedEvent;
import com.splendor.hong.websocket.GameWebSocketHandler;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LobbyEventService {

    private final GameWebSocketHandler gameWebSocketHandler;

    @EventListener
    public void handlePlayerJoined(PlayerJoinedEvent event) {
        System.out.println("LobbyEventService: 이벤트 수신 완료. 방송을 요청합니다.");
        gameWebSocketHandler.broadcastLobbyUpdate();
    }
}
