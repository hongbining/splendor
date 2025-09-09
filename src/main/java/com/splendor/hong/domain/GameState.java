package com.splendor.hong.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import lombok.Data;

@Data
public class GameState {
    private Map<Token, Integer> bank;
    private List<Player> players;
    private List<Noble> nobles;
   
    private int currentPlayerIndex = 0;

    private List<DevelopmentCard> level1CardsOnField = new ArrayList<>();
    private List<DevelopmentCard> level2CardsOnField = new ArrayList<>();
    private List<DevelopmentCard> level3CardsOnField = new ArrayList<>();

    private List<DevelopmentCard> level1Deck = new ArrayList<>();
    private List<DevelopmentCard> level2Deck = new ArrayList<>();
    private List<DevelopmentCard> level3Deck = new ArrayList<>();

    // --- 게임 종료/최종 라운드 관리 ---
    private boolean finalRoundActive = false;      // 15점 트리거 발생 후 최종 라운드 여부
    private Integer victoryTriggerPlayerIndex = null; // 15점에 최초 도달한 플레이어의 인덱스
    private boolean gameOver = false;              // 게임 종료 여부
    private String winnerId;                       // 승자 플레이어 ID
    private Map<String, Integer> finalScores;      // 최종 점수(플레이어ID -> 점수)

    // --- 편의 기능을 위한 헬퍼(Helper) 메서드들 ---

    /**
     * 다음 플레이어에게 턴을 넘깁니다.
     */
    public void nextTurn() {
        this.currentPlayerIndex = (this.currentPlayerIndex + 1) % players.size();
    }

    /**
     * 현재 턴인 플레이어 객체를 반환합니다.
     * @return 현재 턴인 플레이어
     */
    public Player getCurrentPlayer() {
        if (players == null || players.isEmpty()) {
            return null;
        }
        return players.get(currentPlayerIndex);
    }

    /**
     * 현재 필드에 깔린 모든 카드를 하나의 리스트로 반환합니다.
     * @return 필드의 모든 카드 리스트
     */
    public List<DevelopmentCard> getAllCardsOnField() {
        return Stream.of(level1CardsOnField, level2CardsOnField, level3CardsOnField)
                .flatMap(List::stream)
                .collect(Collectors.toList());
    }

    /**
     * 특정 카드를 필드에서 제거합니다.
     * @param cardToRemove 제거할 카드 객체
     * @return 성공적으로 제거했는지 여부
     */
    public boolean removeCardFromField(DevelopmentCard cardToRemove) {
        switch (cardToRemove.getLevel()) {
            case 1: return level1CardsOnField.remove(cardToRemove);
            case 2: return level2CardsOnField.remove(cardToRemove);
            case 3: return level3CardsOnField.remove(cardToRemove);
            default: return false;
        }
    }

    /**
     * 특정 레벨의 덱에서 카드를 한 장 뽑아 필드에 채웁니다.
     * @param level 카드를 채울 레벨
     */
    public void drawAndAddFieldCard(int level) {
        List<DevelopmentCard> deck;
        List<DevelopmentCard> field;

        switch (level) {
            case 1:
                deck = level1Deck;
                field = level1CardsOnField;
                break;
            case 2:
                deck = level2Deck;
                field = level2CardsOnField;
                break;
            case 3:
                deck = level3Deck;
                field = level3CardsOnField;
                break;
            default:
                return; // 잘못된 레벨이면 아무것도 하지 않음
        }

        if (deck != null && !deck.isEmpty()) {
            field.add(deck.remove(0));
        }
    }
}