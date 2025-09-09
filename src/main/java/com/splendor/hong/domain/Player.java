package com.splendor.hong.domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Player {

    private String id;
    private String sessionId;
    private Map<Token, Integer> tokens = new HashMap<>(); // 보유한 토큰
    private List<DevelopmentCard> purchasedCards = new ArrayList<>(); // 구매한 카드
    private List<DevelopmentCard> reservedCards = new ArrayList<>(); // 예약한 카드
    private List<Noble> nobles = new ArrayList<>(); // 귀족 카드

    public Player(String id) {
        this.id = id;
    }

}
