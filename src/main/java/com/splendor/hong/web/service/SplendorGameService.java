package com.splendor.hong.web.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.splendor.hong.domain.DevelopmentCard;
import com.splendor.hong.domain.GameState;
import com.splendor.hong.domain.Noble;
import com.splendor.hong.domain.Player;
import com.splendor.hong.domain.Token;
import com.splendor.hong.web.dto.ActionDto;

@Service
public class SplendorGameService {

    // 게임 시작 로직
    public GameState startGame(List<String> playerIds) {
        int playerCount = playerIds.size();
        if (playerCount < 2 || playerCount > 4) {
            throw new IllegalArgumentException("플레이어는 2명에서 4명까지 가능합니다.");
        }

        GameState gameState = new GameState();

        // 1. 플레이어 초기화
        gameState.setPlayers(
            playerIds.stream().map(Player::new).collect(Collectors.toList())
        );

        // 2. 은행 토큰 초기화
        initializeBank(gameState, playerCount);

        // 3. 전체 카드 덱 생성 (임시 데이터)
        List<DevelopmentCard> allCards = initializeAllCards();

        // 4. 레벨별로 덱 분리 및 섞기
        Collections.shuffle(allCards);
        gameState.setLevel1Deck(allCards.stream().filter(c -> c.getLevel() == 1).collect(Collectors.toList()));
        gameState.setLevel2Deck(allCards.stream().filter(c -> c.getLevel() == 2).collect(Collectors.toList()));
        gameState.setLevel3Deck(allCards.stream().filter(c -> c.getLevel() == 3).collect(Collectors.toList()));

        // 5. 필드에 레벨별로 카드 4장씩 공개
        gameState.setLevel1CardsOnField(drawCards(gameState.getLevel1Deck(), 4));
        gameState.setLevel2CardsOnField(drawCards(gameState.getLevel2Deck(), 4));
        gameState.setLevel3CardsOnField(drawCards(gameState.getLevel3Deck(), 4));

        // 6. 귀족 타일 초기화 (임시 데이터, 플레이어 수 + 1 만큼)
        List<Noble> allNobles = initializeAllNobles();
        Collections.shuffle(allNobles);
        gameState.setNobles(allNobles.subList(0, playerCount + 1));

        return gameState;
    }

    // 도우미 메서드들 (Helper Methods)

    private void initializeBank(GameState gameState, int playerCount) {
        Map<Token, Integer> bank = new HashMap<>();
        int tokenCount;
        // 인원수에 따라 토큰 개수 조절 (2인=6개, 3인=8개, 4인=10개)
        switch (playerCount) {
            case 2: tokenCount = 6; break;
            case 3: tokenCount = 8; break;
            default: tokenCount = 10;
        }
        bank.put(Token.DIAMOND, tokenCount);
        bank.put(Token.SAPPHIRE, tokenCount);
        bank.put(Token.EMERALD, tokenCount);
        bank.put(Token.RUBY, tokenCount);
        bank.put(Token.ONYX, tokenCount);
        bank.put(Token.GOLD, 5); // 황금 토큰은 항상 5개
        gameState.setBank(bank);
    }

    private List<DevelopmentCard> drawCards(List<DevelopmentCard> deck, int count) {
        List<DevelopmentCard> drawnCards = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            if (!deck.isEmpty()) {
                drawnCards.add(deck.remove(0));
            }
        }
        return drawnCards;
    }

    // 실제 게임에서는 모든 카드를 DB나 파일에서 읽어와야 합니다.
    // 여기서는 간단한 테스트를 위해 임시 데이터를 생성합니다.
    private List<DevelopmentCard> initializeAllCards() {
        List<DevelopmentCard> cards = new ArrayList<>();
        // Level 1 Cards (UUID를 사용하여 고유 ID 추가)
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 1, 0, Token.DIAMOND, Map.of(Token.ONYX, 1, Token.RUBY, 1, Token.EMERALD, 1, Token.SAPPHIRE, 1)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 1, 0, Token.SAPPHIRE, Map.of(Token.DIAMOND, 2, Token.EMERALD, 1)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 1, 1, Token.ONYX, Map.of(Token.RUBY, 4)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 1, 0, Token.RUBY, Map.of(Token.DIAMOND, 1, Token.SAPPHIRE, 2)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 1, 0, Token.EMERALD, Map.of(Token.ONYX, 3)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 1, 0, Token.DIAMOND, Map.of(Token.RUBY, 1, Token.SAPPHIRE, 1, Token.ONYX, 1)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 1, 0, Token.SAPPHIRE, Map.of(Token.EMERALD, 2, Token.ONYX, 2)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 1, 0, Token.ONYX, Map.of(Token.DIAMOND, 1, Token.EMERALD, 3)));

        // Level 2 Cards
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 2, 2, Token.DIAMOND, Map.of(Token.ONYX, 5)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 2, 3, Token.RUBY, Map.of(Token.RUBY, 6)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 2, 2, Token.SAPPHIRE, Map.of(Token.SAPPHIRE, 5)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 2, 1, Token.EMERALD, Map.of(Token.DIAMOND, 3, Token.SAPPHIRE, 2, Token.ONYX, 2)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 2, 2, Token.ONYX, Map.of(Token.DIAMOND, 1, Token.SAPPHIRE, 4, Token.EMERALD, 2)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 2, 1, Token.DIAMOND, Map.of(Token.ONYX, 3, Token.RUBY, 2, Token.EMERALD, 3)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 2, 2, Token.RUBY, Map.of(Token.DIAMOND, 5, Token.ONYX, 3)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 2, 2, Token.EMERALD, Map.of(Token.EMERALD, 5)));

        // Level 3 Cards
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 3, 4, Token.SAPPHIRE, Map.of(Token.SAPPHIRE, 7)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 3, 5, Token.ONYX, Map.of(Token.ONYX, 7, Token.DIAMOND, 3)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 3, 3, Token.DIAMOND, Map.of(Token.RUBY, 3, Token.ONYX, 3, Token.SAPPHIRE, 5, Token.EMERALD, 3)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 3, 4, Token.EMERALD, Map.of(Token.EMERALD, 7)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 3, 5, Token.RUBY, Map.of(Token.RUBY, 7, Token.SAPPHIRE, 3)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 3, 4, Token.ONYX, Map.of(Token.ONYX, 7)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 3, 3, Token.SAPPHIRE, Map.of(Token.DIAMOND, 3, Token.RUBY, 5, Token.EMERALD, 3, Token.ONYX, 3)));
        cards.add(new DevelopmentCard(UUID.randomUUID().toString(), 3, 4, Token.DIAMOND, Map.of(Token.DIAMOND, 7)));

        return cards;
    }

    private List<Noble> initializeAllNobles() {
        List<Noble> nobles = new ArrayList<>();
        // UUID를 사용하여 고유 ID 추가
        nobles.add(new Noble(UUID.randomUUID().toString(), 3, Map.of(Token.ONYX, 3, Token.RUBY, 3, Token.DIAMOND, 3)));
        nobles.add(new Noble(UUID.randomUUID().toString(), 3, Map.of(Token.SAPPHIRE, 3, Token.EMERALD, 3, Token.DIAMOND, 3)));
        nobles.add(new Noble(UUID.randomUUID().toString(), 3, Map.of(Token.ONYX, 4, Token.RUBY, 4)));
        nobles.add(new Noble(UUID.randomUUID().toString(), 3, Map.of(Token.SAPPHIRE, 4, Token.DIAMOND, 4)));
        nobles.add(new Noble(UUID.randomUUID().toString(), 3, Map.of(Token.EMERALD, 4, Token.RUBY, 4)));
        return nobles;
    }

    public GameState performAction(GameState currentState, ActionDto actionDto) {
        // 1. 액션을 수행할 플레이어를 찾습니다.
        Player currentPlayer = currentState.getCurrentPlayer();
        if (currentPlayer == null || !currentPlayer.getId().equals(actionDto.getPlayerId())) {
            throw new IllegalStateException("당신의 턴이 아닙니다.");
        }

        switch (actionDto.getActionType()) {
            case TAKE_TOKENS:
                handleTakeTokens(currentState, currentPlayer, actionDto.getTokens());
                break;
            case BUY_CARD:
                handleBuyCard(currentState, currentPlayer, actionDto.getCardId());
                break;
            case RESERVE_CARD: // ▼▼▼ 새로운 case 추가 ▼▼▼
                handleReserveCard(currentState, currentPlayer, actionDto.getCardId());
                break;
        }

        // 점수 체크 및 최종 라운드 트리거/종료 판정
        handleScoringAndFinalRound(currentState, currentPlayer);

        // 턴 넘기기
        currentState.nextTurn();

        // 최종 라운드 진행 중이고, 트리거 플레이어의 턴으로 돌아왔다면 게임 종료
        if (Boolean.TRUE.equals(currentState.isFinalRoundActive())
                && currentState.getVictoryTriggerPlayerIndex() != null
                && currentState.getCurrentPlayerIndex() == currentState.getVictoryTriggerPlayerIndex()
                && !Boolean.TRUE.equals(currentState.isGameOver())) {
            finalizeGame(currentState);
        }

        return currentState;
    }

    private void handleScoringAndFinalRound(GameState gameState, Player actedPlayer) {
        int score = calculatePlayerScore(actedPlayer);
        // 15점 이상 최초 도달 시 최종 라운드 트리거
        if (score >= 15 && !Boolean.TRUE.equals(gameState.isFinalRoundActive())) {
            gameState.setFinalRoundActive(true);
            gameState.setVictoryTriggerPlayerIndex(gameState.getCurrentPlayerIndex());
        }
    }

    private int calculatePlayerScore(Player player) {
        int score = 0;
        if (player.getPurchasedCards() != null) {
            score += player.getPurchasedCards().stream().mapToInt(DevelopmentCard::getPrestigePoints).sum();
        }
        if (player.getNobles() != null) {
            score += player.getNobles().stream().mapToInt(n -> n.getPrestigePoints()).sum();
        }
        return score;
    }

    private void finalizeGame(GameState gameState) {
        // 최종 점수 집계
        Map<String, Integer> scores = new HashMap<>();
        String winnerId = null;
        int best = Integer.MIN_VALUE;
        for (Player p : gameState.getPlayers()) {
            int s = calculatePlayerScore(p);
            scores.put(p.getId(), s);
            if (s > best) {
                best = s;
                winnerId = p.getId();
            }
        }
        gameState.setFinalScores(scores);
        gameState.setWinnerId(winnerId);
        gameState.setGameOver(true);
    }

    /**
     * 카드 구매 액션을 처리하는 private 메서드
     */
    private void handleBuyCard(GameState gameState, Player player, String cardId) {
        // 1. 구매하려는 카드를 필드 또는 예약 목록에서 찾습니다.
        DevelopmentCard cardToBuy = gameState.getAllCardsOnField().stream()
            .filter(card -> card.getId().equals(cardId))
            .findFirst()
            .orElse(null);

        boolean boughtFromField = true;
        if (cardToBuy == null) {
            // 예약 카드에서 찾기
            cardToBuy = player.getReservedCards().stream()
                .filter(card -> card.getId().equals(cardId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 카드입니다: " + cardId));
            boughtFromField = false;
        }

        // 2. 이 액션이 유효한지 검증합니다.
        Map<Token, Integer> payment = validateBuyCard(player, cardToBuy);

        // 3. 검증 통과 시, 상태를 변경합니다.
        // 플레이어의 토큰 감소 및 은행 토큰 증가
        Map<Token, Integer> playerTokens = player.getTokens();
        Map<Token, Integer> bank = gameState.getBank();
        payment.forEach((token, amount) -> {
            playerTokens.merge(token, -amount, Integer::sum);
            bank.merge(token, amount, Integer::sum);
        });

        // 카드 소유권 이전
        if (boughtFromField) {
            // 필드에서 구매한 경우: 필드에서 제거하고 동일 레벨 새 카드 보충
            gameState.removeCardFromField(cardToBuy);
        } else {
            // 예약에서 구매한 경우: 예약 목록에서 제거
            player.getReservedCards().remove(cardToBuy);
        }
        player.getPurchasedCards().add(cardToBuy);

        // 필드에서 구매한 경우에만 새 카드 보충
        if (boughtFromField) {
            gameState.drawAndAddFieldCard(cardToBuy.getLevel());
        }

        // 귀족 방문 조건 확인 로직 추가
        checkAndHandleNobleVisit(gameState, player);
    }

    /**
     * 카드 구매 액션의 유효성을 검증하는 private 메서드
     * @return 플레이어가 실제로 지불해야 할 토큰 정보
     */
    private Map<Token, Integer> validateBuyCard(Player player, DevelopmentCard cardToBuy) {
        Map<Token, Integer> payment = new HashMap<>(); // 실제 지불할 토큰
        int goldTokenNeeded = 0; // 부족해서 사용해야 할 황금 토큰 개수

        // 1. 플레이어가 가진 카드들의 할인 혜택을 계산합니다.
        Map<Token, Long> discounts = player.getPurchasedCards().stream()
            .collect(Collectors.groupingBy(DevelopmentCard::getGemType, Collectors.counting()));

        // 2. 카드의 비용을 하나씩 확인하며 지불해야 할 토큰을 계산합니다.
        for (Map.Entry<Token, Integer> cost : cardToBuy.getCost().entrySet()) {
            Token tokenType = cost.getKey();
            int requiredAmount = cost.getValue();
            int discountAmount = discounts.getOrDefault(tokenType, 0L).intValue();
            int playerTokenAmount = player.getTokens().getOrDefault(tokenType, 0);

            int needed = requiredAmount - discountAmount;
            if (needed > 0) {
                int payable = Math.min(needed, playerTokenAmount);
                payment.put(tokenType, payable);
                goldTokenNeeded += (needed - payable);
            }
        }

        // 3. 부족한 양을 황금 토큰으로 지불할 수 있는지 확인합니다.
        if (goldTokenNeeded > player.getTokens().getOrDefault(Token.GOLD, 0)) {
            throw new IllegalArgumentException("토큰이 부족하여 카드를 구매할 수 없습니다.");
        }
        
        if (goldTokenNeeded > 0) {
            payment.put(Token.GOLD, goldTokenNeeded);
        }

        return payment;
}

    /**
     * 토큰 가져가기 액션을 처리하는 private 메서드
     */
    private void handleTakeTokens(GameState gameState, Player player, List<Token> tokensToTake) {
        // 1. 이 액션이 유효한지 검증합니다.
        validateTakeTokens(gameState, tokensToTake);

        // 2. 검증을 통과했다면, 상태를 변경합니다.
        Map<Token, Integer> bank = gameState.getBank();
        Map<Token, Integer> playerTokens = player.getTokens();

        // 토큰 상한(10개) 검증: 가져갈 수량을 더한 결과가 10을 초과하면 허용하지 않음
        int playerTokenTotal = playerTokens.values().stream().mapToInt(Integer::intValue).sum();
        int incoming = tokensToTake.size();
        if (playerTokenTotal + incoming > 10) {
            throw new IllegalArgumentException("보유 토큰이 10개를 초과할 수 없습니다. (현재: " + playerTokenTotal + ", 추가: " + incoming + ")");
        }

        for (Token token : tokensToTake) {
            // 은행의 토큰은 1개 줄이고
            bank.merge(token, -1, Integer::sum);
            // 플레이어의 토큰은 1개 늘립니다.
            playerTokens.merge(token, 1, Integer::sum);
        }
    }

    /**
     * 토큰 가져가기 액션의 유효성을 검증하는 private 메서드
     */
    private void validateTakeTokens(GameState gameState, List<Token> tokensToTake) {
        if (tokensToTake == null || tokensToTake.isEmpty()) {
            throw new IllegalArgumentException("가져갈 토큰을 선택해야 합니다.");
        }
        
        // GOLD 토큰은 직접 가져갈 수 없음 (예약 시에만 획득 가능)
        if (tokensToTake.stream().anyMatch(t -> t == Token.GOLD)) {
            throw new IllegalArgumentException("황금 토큰(GOLD)은 직접 가져갈 수 없습니다.");
        }

        // 규칙: 서로 다른 색깔 3개 가져가기
        if (tokensToTake.size() == 3) {
            if (tokensToTake.stream().distinct().count() != 3) {
                throw new IllegalArgumentException("3개의 토큰을 가져갈 경우, 모두 다른 색깔이어야 합니다.");
            }
            for (Token token : tokensToTake) {
                if (gameState.getBank().getOrDefault(token, 0) < 1) {
                    throw new IllegalArgumentException("은행에 없는 토큰을 가져갈 수 없습니다: " + token);
                }
            }
        } 
        // 규칙: 같은 색깔 2개 가져가기
        else if (tokensToTake.size() == 2) {
            if (!tokensToTake.get(0).equals(tokensToTake.get(1))) {
                throw new IllegalArgumentException("2개의 토큰을 가져갈 경우, 같은 색깔이어야 합니다.");
            }
            Token token = tokensToTake.get(0);
            if (gameState.getBank().getOrDefault(token, 0) < 4) {
                throw new IllegalArgumentException("같은 색 토큰 2개를 가져가려면 은행에 4개 이상 남아있어야 합니다.");
            }
        } 
        // 그 외는 잘못된 요청
        else {
            throw new IllegalArgumentException("토큰은 다른 색 3개 또는 같은 색 2개만 가져갈 수 있습니다.");
        }
    }

    /**
     * 카드 예약 액션을 처리하는 private 메서드
     */
    private void handleReserveCard(GameState gameState, Player player, String cardId) {
        // 1. 예약 규칙을 만족하는지 검증합니다.
        validateReserveCard(player);

        // 2. 예약하려는 카드를 필드에서 찾습니다.
        DevelopmentCard cardToReserve = gameState.getAllCardsOnField().stream()
                .filter(card -> card.getId().equals(cardId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 카드입니다: " + cardId));

        // 3. 상태를 변경합니다.
        // 필드에서 카드 제거 및 플레이어의 예약 카드 목록에 추가
        gameState.removeCardFromField(cardToReserve);
        player.getReservedCards().add(cardToReserve);

        // 4. 황금 토큰이 은행에 있으면 하나를 플레이어에게 지급합니다.
        if (gameState.getBank().getOrDefault(Token.GOLD, 0) > 0) {
            // 토큰 상한(10개) 검증: GOLD 지급 시 10개 초과 불가
            int playerTokenTotal = player.getTokens().values().stream().mapToInt(Integer::intValue).sum();
            if (playerTokenTotal + 1 > 10) {
                throw new IllegalArgumentException("황금 토큰을 받으면 보유 토큰이 10개를 초과합니다.");
            }
            gameState.getBank().merge(Token.GOLD, -1, Integer::sum);
            player.getTokens().merge(Token.GOLD, 1, Integer::sum);
        }
        
        // 5. 필드에 새 카드를 한 장 채웁니다.
        gameState.drawAndAddFieldCard(cardToReserve.getLevel());
    }

    /**
     * 카드 예약 액션의 유효성을 검증하는 private 메서드
     */
    private void validateReserveCard(Player player) {
        // 스플렌더 규칙: 예약은 최대 3장까지만 가능합니다.
        if (player.getReservedCards().size() >= 3) {
            throw new IllegalArgumentException("더 이상 카드를 예약할 수 없습니다 (최대 3장).");
        }
        // 토큰 상한(10개) 사전 안내를 위해 현재 보유 개수 노출 (실제 검증은 지급 시점에 수행)
    }

    /**
     * 플레이어가 귀족 방문 조건을 만족하는지 확인하고 처리합니다.
     */
    private void checkAndHandleNobleVisit(GameState gameState, Player player) {
        // 1. 플레이어가 가진 카드 보너스를 색깔별로 집계합니다.
        Map<Token, Long> cardBonuses = player.getPurchasedCards().stream()
                .collect(Collectors.groupingBy(DevelopmentCard::getGemType, Collectors.counting()));

        // 2. 방문 가능한 귀족이 있는지 확인합니다.
        Noble eligibleNoble = null;
        for (Noble noble : gameState.getNobles()) {
            boolean canVisit = true;
            for (Map.Entry<Token, Integer> requirement : noble.getRequiredCards().entrySet()) {
                if (cardBonuses.getOrDefault(requirement.getKey(), 0L) < requirement.getValue()) {
                    canVisit = false;
                    break;
                }
            }
            if (canVisit) {
                eligibleNoble = noble;
                break; // 한 턴에는 한 명의 귀족만 방문 가능
            }
        }

        // 3. 방문 가능한 귀족이 있다면, 상태를 변경합니다.
        if (eligibleNoble != null) {
            gameState.getNobles().remove(eligibleNoble); // 필드에서 귀족 제거
            player.getNobles().add(eligibleNoble);       // 플레이어에게 귀족 추가
        }
    }

}
