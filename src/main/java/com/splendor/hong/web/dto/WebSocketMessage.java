package com.splendor.hong.web.dto;

import com.fasterxml.jackson.databind.JsonNode;

import lombok.Data;

@Data
public class WebSocketMessage {
    private String type; // 메시지 종류 (예: "JOIN_LOBBY", "GAME_ACTION")
    private String gameId;
    private JsonNode payload; // 실제 데이터 (JSON 형태)
}
