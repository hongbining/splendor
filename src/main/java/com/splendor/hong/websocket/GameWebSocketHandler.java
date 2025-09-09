package com.splendor.hong.websocket;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.splendor.hong.domain.GameState;
import com.splendor.hong.web.data.SplendorGameData;
import com.splendor.hong.web.dto.ActionDto;
import com.splendor.hong.web.dto.WebSocketMessage;
import com.splendor.hong.web.service.LobbyManager;
import com.splendor.hong.web.service.SplendorGameDataRepository;
import com.splendor.hong.web.service.SplendorGameService;

import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.group.ChannelGroup;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.RequiredArgsConstructor;

@Component
@Sharable
@RequiredArgsConstructor
public class GameWebSocketHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    private final SplendorGameService splendorGameService;
    private final SplendorGameDataRepository gameDataRepository;
    private final GameRoomManager gameRoomManager;
    private final LobbyManager lobbyManager;
    private final ObjectMapper objectMapper;
    private static final String LOBBY_ID = "lobby";

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame msg) throws Exception {
        String requestJson = msg.text();
        try {
            WebSocketMessage webSocketMessage = objectMapper.readValue(requestJson, WebSocketMessage.class);
            String gameId = webSocketMessage.getGameId();

            switch (webSocketMessage.getType()) {
                case "JOIN_LOBBY":
                    handleJoinLobby(ctx, webSocketMessage.getPayload());
                    break;
                case "CREATE_GAME":
                    handleCreateGame(ctx);
                    break;
                case "RESTART_GAME":
                    handleRestartGame(ctx, gameId);
                    break;
                case "JOIN_GAME":
                    handleJoinGame(ctx, gameId);
                    break;
                case "GAME_ACTION":
                    handleGameAction(ctx, gameId, webSocketMessage.getPayload());
                    break;
            }
        } catch (Exception e) {
            String errorMessage = "ERROR: " + e.getMessage();
            ctx.channel().writeAndFlush(new TextWebSocketFrame(errorMessage));
            e.printStackTrace();
        }
    }

    public void broadcastLobbyUpdate() {
        try {
            Map<String, Object> response = Map.of(
                "type", "LOBBY_UPDATE",
                "players", lobbyManager.getPlayerIds()
            );
            String responseJson = objectMapper.writeValueAsString(response);
            
            ChannelGroup lobbyGroup = gameRoomManager.getRoom(LOBBY_ID);
            if (lobbyGroup != null) {
                lobbyGroup.writeAndFlush(new TextWebSocketFrame(responseJson));
                System.out.println("로비 업데이트를 방송했습니다.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void handleJoinLobby(ChannelHandlerContext ctx, JsonNode payload) {
        String playerId = payload.get("playerId").asText();
        if (playerId != null && !playerId.isEmpty()) {
            lobbyManager.addPlayer(ctx.channel().id().asShortText(), playerId);
            System.out.println(playerId + "님이 로비에 참여. 현재 인원: " + lobbyManager.getPlayerIds());
            broadcastLobbyUpdate();
        }
    }

    private void handleCreateGame(ChannelHandlerContext ctx) throws Exception {
        String newGameId = UUID.randomUUID().toString();
        List<String> playerIds = new ArrayList<>(lobbyManager.getPlayerIds());
        // 2~4명만 허용
        if (playerIds.size() < 2) return;
        if (playerIds.size() > 4) {
            // 앞 4명만 사용 (로비 입장 순서 기준)
            playerIds = playerIds.subList(0, 4);
        }

        GameState newGame = splendorGameService.startGame(playerIds);
        String gameStateJson = objectMapper.writeValueAsString(newGame);
        gameDataRepository.save(new SplendorGameData(newGameId, gameStateJson));
        
        System.out.println("게임 생성됨 (ID: " + newGameId + ", 인원: " + playerIds.size() + ")");

        Map<String, String> response = Map.of("type", "GAME_CREATED", "gameId", newGameId);
        String responseJson = objectMapper.writeValueAsString(response);
        
        ChannelGroup lobbyGroup = gameRoomManager.getRoom(LOBBY_ID);
        if (lobbyGroup != null) {
            lobbyGroup.writeAndFlush(new TextWebSocketFrame(responseJson));
        }
    }

    private void handleJoinGame(ChannelHandlerContext ctx, String gameId) {
        if (gameId != null && !gameId.isEmpty()) {
            gameRoomManager.joinRoom(gameId, ctx.channel());
        }
    }

    private void handleGameAction(ChannelHandlerContext ctx, String gameId, JsonNode payload) throws Exception {
        ActionDto actionDto = objectMapper.treeToValue(payload, ActionDto.class);
        SplendorGameData gameData = gameDataRepository.findById(gameId)
                .orElseThrow(() -> new IllegalStateException("게임(" + gameId + ")을 찾을 수 없습니다."));
        
        GameState currentGame = objectMapper.readValue(gameData.getGameStateJson(), GameState.class);
        GameState updatedState = splendorGameService.performAction(currentGame, actionDto);
        
        gameData.setGameStateJson(objectMapper.writeValueAsString(updatedState));
        gameDataRepository.save(gameData);

        String updatedStateJson = objectMapper.writeValueAsString(updatedState);
        ChannelGroup gameRoom = gameRoomManager.getRoom(gameId);
        if (gameRoom != null) {
            gameRoom.writeAndFlush(new TextWebSocketFrame(updatedStateJson));
        }
    }

    private void handleRestartGame(ChannelHandlerContext ctx, String gameId) throws Exception {
        if (gameId == null || gameId.isEmpty()) return;
        // 기존 게임에서 참가자 목록을 복원
        SplendorGameData gameData = gameDataRepository.findById(gameId)
                .orElseThrow(() -> new IllegalStateException("게임(" + gameId + ")을 찾을 수 없습니다."));
        GameState currentGame = objectMapper.readValue(gameData.getGameStateJson(), GameState.class);
        if (currentGame.getPlayers() == null || currentGame.getPlayers().isEmpty()) return;
        List<String> playerIds = currentGame.getPlayers().stream().map(p -> p.getId()).toList();

        GameState newGame = splendorGameService.startGame(playerIds);
        String gameStateJson = objectMapper.writeValueAsString(newGame);
        gameData.setGameStateJson(gameStateJson);
        gameDataRepository.save(gameData);

        String updatedStateJson = objectMapper.writeValueAsString(newGame);
        ChannelGroup gameRoom = gameRoomManager.getRoom(gameId);
        if (gameRoom != null) {
            gameRoom.writeAndFlush(new TextWebSocketFrame(updatedStateJson));
        }
    }

    @Override
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        gameRoomManager.joinRoom(LOBBY_ID, ctx.channel());
    }

     @Override
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
        String channelId = ctx.channel().id().asShortText();
        String playerId = lobbyManager.removePlayer(channelId);
        if (playerId != null) {
            System.out.println(playerId + "님이 로비에서 나갔습니다.");
            gameRoomManager.getRoom(LOBBY_ID).remove(ctx.channel());
            broadcastLobbyUpdate();
        }
    }
}