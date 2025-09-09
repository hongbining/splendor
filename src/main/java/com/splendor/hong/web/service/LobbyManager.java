package com.splendor.hong.web.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class LobbyManager {
    // 입장 순서를 보존하기 위해 LinkedHashMap 사용 (삽입 순서 유지)
    private final Map<String, String> playersInLobby = new LinkedHashMap<>(); // key: channelId, value: playerId

    public synchronized void addPlayer(String channelId, String playerId) {
        // 동일 채널 재등록 시 순서 꼬임 방지: 기존 항목 제거 후 재삽입
        playersInLobby.remove(channelId);
        playersInLobby.put(channelId, playerId);
    }

    public synchronized String removePlayer(String channelId) {
        return playersInLobby.remove(channelId);
    }

    public synchronized Collection<String> getPlayerIds() {
        // 현재 순서를 보존한 스냅샷을 반환
        List<String> ordered = new ArrayList<>(playersInLobby.values());
        return ordered;
    }
}