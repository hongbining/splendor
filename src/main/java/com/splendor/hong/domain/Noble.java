package com.splendor.hong.domain;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Noble {
    private String id;
    private int prestigePoints;
    private Map<Token, Integer> requiredCards; // 필요한 카드 조합
}
