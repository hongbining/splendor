package com.splendor.hong.web.dto;

import java.util.List;

import com.splendor.hong.domain.Token;

import lombok.Data;

@Data
public class ActionDto {
    
    private String playerId;
    private ActionType actionType;
    
    // 토큰 가져가기 액션에 사용될 필드
    private List<Token> tokens;
    
    private String cardId; 
    
    public enum ActionType {
        TAKE_TOKENS,
        BUY_CARD,
        RESERVE_CARD
    }
}
