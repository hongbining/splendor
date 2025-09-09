package com.splendor.hong.domain;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DevelopmentCard {
    private String id;
    private int level; // 카드 레벨 (1, 2, 3)
    private int prestigePoints; // 명성 점수
    private Token gemType; // 카드가 제공하는 보석 종류
    private Map<Token, Integer> cost; // 카드를 구매하기 위한 비용
}
