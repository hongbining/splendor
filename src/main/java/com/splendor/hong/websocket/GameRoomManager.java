package com.splendor.hong.websocket;

import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import io.netty.channel.Channel;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.util.concurrent.GlobalEventExecutor;

@Component
public class GameRoomManager {

    // key: gameId, value: 해당 게임방에 접속한 유저들의 채널 그룹
    private final ConcurrentHashMap<String, ChannelGroup> gameRooms = new ConcurrentHashMap<>();

    public void joinRoom(String gameId, Channel channel) {
        // gameId에 해당하는 채널 그룹을 찾거나(get), 없으면(ifAbsent) 새로 생성(compute)합니다.
        ChannelGroup channelGroup = gameRooms.computeIfAbsent(gameId, id -> new DefaultChannelGroup(GlobalEventExecutor.INSTANCE));
        channelGroup.add(channel);
        System.out.println(channel.id() + " 님이 " + gameId + " 방에 참여했습니다.");
    }

    public void leaveRoom(String gameId, Channel channel) {
        ChannelGroup channelGroup = gameRooms.get(gameId);
        if (channelGroup != null) {
            channelGroup.remove(channel);
            System.out.println(channel.id() + " 님이 " + gameId + " 방에서 나갔습니다.");
        }
    }

    public ChannelGroup getRoom(String gameId) {
        return gameRooms.get(gameId);
    }
}
