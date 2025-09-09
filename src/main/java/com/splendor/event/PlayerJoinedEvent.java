package com.splendor.event;

import org.springframework.context.ApplicationEvent;

import lombok.Getter;

@Getter
public class PlayerJoinedEvent extends ApplicationEvent{

    private final String sessionId;
    private final String playerId;

    public PlayerJoinedEvent(Object source, String sessionId, String playerId) {
        super(source);
        this.sessionId = sessionId;
        this.playerId = playerId;
    }

}
