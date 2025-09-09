// HTML 태그의 data-* 속성에서 서버가 넘겨준 초기 데이터 가져오기
const rootElement = document.documentElement;
const myPlayerId = rootElement.dataset.myPlayerId;
const initialGameState = JSON.parse(rootElement.dataset.initialGameState);
const gameId = rootElement.dataset.gameId;

let currentGameState = null;
let previousGameState = null; // 귀족 방문 등 변화 감지를 위해 직전 상태 보관
let selectedTokens = [];
const WS_URL = (location.protocol === 'https:' ? 'wss://' : 'ws://') + location.hostname + ':8081/ws';
const socket = new WebSocket(WS_URL);

socket.onopen = () => {
    console.log('게임 WebSocket 서버에 연결되었습니다.');
    const joinMessage = { type: 'JOIN_GAME', gameId: gameId };
    socket.send(JSON.stringify(joinMessage));
};
socket.onerror = (error) => console.error('WebSocket 에러:', error);

socket.onmessage = (event) => {
    if (event.data.startsWith("ERROR:")) {
        alert(event.data);
        clearTokenSelection();
        return;
    }
    const msg = JSON.parse(event.data);
    // 로비 방송 메시지(type 존재)는 무시하고, 순수 게임 상태만 처리
    if (msg && typeof msg === 'object' && 'type' in msg) {
        return;
    }
    updateGameBoard(msg || {});
};

function updateGameBoard(gameState) {
    // 변화 감지(귀족 방문 등) 먼저 처리
    if (previousGameState) {
        handleNobleVisitEffects(previousGameState, gameState);
    }
    previousGameState = currentGameState;
    currentGameState = gameState;
    const safeBank = gameState.bank || {};
    const l1 = gameState.level1CardsOnField || [];
    const l2 = gameState.level2CardsOnField || [];
    const l3 = gameState.level3CardsOnField || [];
    const nobles = gameState.nobles || [];
    const players = gameState.players || [];
    updateTokens(safeBank);
    updateCards(l1, l2, l3);
    updateNobles(nobles);
    updatePlayers(players);
    updateTurnInfo(gameState);

    // 게임 종료 모달 처리
    if (gameState.gameOver) {
        showGameOverModal(gameState);
    } else if (gameState.finalRoundActive) {
        showToast('최종 라운드가 시작되었습니다. (15점 도달)');
    }
}

function updateTokens(bank) {
    const tokenBankDiv = document.getElementById('token-bank');
    tokenBankDiv.innerHTML = '<h4>토큰</h4>';
    for (const tokenType in bank || {}) {
        if (tokenType === 'GOLD' || bank[tokenType] === 0) continue;
        const count = bank[tokenType];
        const stackDiv = document.createElement('div');
        stackDiv.className = 'token-stack';
        const tokenDiv = document.createElement('div');
        tokenDiv.className = `token-display ${tokenType}`;
        tokenDiv.dataset.tokenType = tokenType;
        tokenDiv.textContent = tokenType[0];
        const countSpan = document.createElement('span');
        countSpan.className = 'token-count';
        countSpan.textContent = `${count}개`;
        stackDiv.appendChild(tokenDiv);
        stackDiv.appendChild(countSpan);
        stackDiv.addEventListener('click', () => handleTokenClick(tokenType, bank));
        tokenBankDiv.appendChild(stackDiv);
    }
}

function handleTokenClick(tokenType, bank) {
    const isMyTurn = currentGameState && currentGameState.players[currentGameState.currentPlayerIndex].id === myPlayerId;
    if (!isMyTurn) return;

    const tokenCountInSelection = selectedTokens.filter(t => t === tokenType).length;

    // 스플렌더 규칙에 따른 토큰 선택 로직
    if (selectedTokens.length === 0) {
        // 첫 번째 토큰 선택
        selectedTokens.push(tokenType);
    } else if (selectedTokens.length === 1) {
        const firstToken = selectedTokens[0];
        if (firstToken === tokenType) {
            // 같은 토큰 2개 선택 시도
            if (bank[tokenType] >= 4) {
                selectedTokens.push(tokenType);
            } else {
                alert("같은 색깔 토큰 2개를 가져가려면 은행에 4개 이상 있어야 합니다.");
                return;
            }
        } else {
            // 다른 토큰 선택 (서로 다른 색깔 3개 규칙)
            selectedTokens.push(tokenType);
        }
    } else if (selectedTokens.length === 2) {
        const firstToken = selectedTokens[0];
        const secondToken = selectedTokens[1];
        
        if (firstToken === secondToken) {
            // 이미 같은 토큰 2개를 선택한 상태 - 선택 해제만 가능
            if (tokenType === firstToken) {
                // 같은 토큰 2개 중 1개 제거
                const indexToRemove = selectedTokens.indexOf(tokenType);
                selectedTokens.splice(indexToRemove, 1);
            } else {
                alert("같은 색깔 토큰 2개를 선택했습니다. 다른 색깔을 추가할 수 없습니다.");
                return;
            }
        } else {
            // 서로 다른 토큰 2개를 선택한 상태
            if (tokenType === firstToken || tokenType === secondToken) {
                // 이미 선택된 토큰 클릭 - 선택 해제
                selectedTokens = selectedTokens.filter(t => t !== tokenType);
            } else {
                // 3번째 다른 토큰 선택
                selectedTokens.push(tokenType);
            }
        }
    } else if (selectedTokens.length === 3) {
        // 3개 선택된 상태 - 선택 해제만 가능
        if (tokenCountInSelection > 0) {
            selectedTokens = selectedTokens.filter(t => t !== tokenType);
        } else {
            alert("최대 3개의 토큰만 선택할 수 있습니다.");
            return;
        }
    }
    
    updateTokenSelectionUI();
}

function updateTokenSelectionUI() {
    document.querySelectorAll('.token-display').forEach(el => { 
        el.classList.remove('selected', 'selected-double');
    });

    const counts = selectedTokens.reduce((acc, val) => {
        acc[val] = (acc[val] || 0) + 1;
        return acc;
    }, {});

    for (const tokenType in counts) {
        const tokenDiv = document.querySelector(`.token-display[data-token-type='${tokenType}']`);
        if (tokenDiv) {
            if (counts[tokenType] === 2) {
                tokenDiv.classList.add('selected-double');
                tokenDiv.title = `${tokenType} 토큰 2개 선택됨 (같은 색깔 2개 규칙)`;
            } else if (counts[tokenType] === 1) {
                tokenDiv.classList.add('selected');
                tokenDiv.title = `${tokenType} 토큰 1개 선택됨`;
            }
        }
    }
    
    // 선택 상태에 따른 안내 메시지 업데이트
    updateSelectionStatusMessage();
    updateClearButtonVisibility();
}

function updateSelectionStatusMessage() {
    let statusMessage = '';
    
    if (selectedTokens.length === 0) {
        statusMessage = '토큰을 선택하세요: 같은 색깔 2개 또는 서로 다른 색깔 3개';
    } else if (selectedTokens.length === 1) {
        const firstToken = selectedTokens[0];
        const bankCount = currentGameState ? currentGameState.bank[firstToken] : 0;
        if (bankCount >= 4) {
            statusMessage = `${firstToken} 토큰 1개 선택됨. 같은 색깔 1개 더 또는 다른 색깔 2개 더 선택 가능`;
        } else {
            statusMessage = `${firstToken} 토큰 1개 선택됨. 다른 색깔 2개 더 선택 가능 (같은 색깔은 은행에 4개 이상 필요)`;
        }
    } else if (selectedTokens.length === 2) {
        if (selectedTokens[0] === selectedTokens[1]) {
            statusMessage = `같은 색깔 토큰 2개 선택됨 (${selectedTokens[0]}) - 완료!`;
        } else {
            statusMessage = '서로 다른 색깔 토큰 2개 선택됨. 다른 색깔 1개 더 선택 가능';
        }
    } else if (selectedTokens.length === 3) {
        const uniqueTokens = new Set(selectedTokens);
        if (uniqueTokens.size === 3) {
            statusMessage = '서로 다른 색깔 토큰 3개 선택됨 - 완료!';
        } else {
            statusMessage = '잘못된 선택입니다. 선택을 취소하고 다시 선택하세요';
        }
    }
    
    // 상태 메시지를 표시할 요소가 있는지 확인하고 업데이트
    let statusElement = document.getElementById('token-selection-status');
    if (!statusElement) {
        statusElement = document.createElement('div');
        statusElement.id = 'token-selection-status';
        statusElement.style.cssText = 'margin-top: 10px; font-size: 0.9em; color: #666; font-style: italic;';
        document.getElementById('actions').appendChild(statusElement);
    }
    statusElement.textContent = statusMessage;
}

function updateClearButtonVisibility() {
    const clearBtn = document.getElementById('clear-selection-btn');
    if (clearBtn) clearBtn.style.display = selectedTokens.length > 0 ? 'inline-block' : 'none';
}

function clearTokenSelection() {
    selectedTokens = [];
    updateTokenSelectionUI();
}

function updateCards(level1, level2, level3) {
    const cardFieldDiv = document.getElementById('card-field');
    cardFieldDiv.innerHTML = '<h4>개발 카드</h4>';
    [level3 || [], level2 || [], level1 || []].forEach((levelCards) => {
        const levelContainer = document.createElement('div');
        levelContainer.className = 'card-level-container';
        (levelCards || []).forEach(card => {
            const cardDiv = document.createElement('div');
            cardDiv.className = 'card';
            cardDiv.dataset.cardId = card.id;
            let costHtml = Object.entries(card.cost || {}).map(([token, amount]) => `<div>${token}: ${amount}</div>`).join('');
            cardDiv.innerHTML = `<div class="card-info"><b>${card.prestigePoints}점</b></div><div class="card-info">${card.gemType}</div><div class="card-info">${costHtml}</div>`;
            cardDiv.addEventListener('click', () => handleCardClick(card));
            levelContainer.appendChild(cardDiv);
        });
        cardFieldDiv.appendChild(levelContainer);
    });
}

function updateNobles(nobles) {
    const nobleAreaDiv = document.getElementById('noble-area');
    nobleAreaDiv.innerHTML = '<h4>귀족 타일</h4>';
    (nobles || []).forEach(noble => {
        const nobleDiv = document.createElement('div');
        nobleDiv.className = 'noble-tile';
        // 요구조건 표시
        let reqHtml = '';
        if (noble.requiredCards) {
            reqHtml = Object.entries(noble.requiredCards)
                .map(([token, amount]) => `<span class="noble-req">${token}: ${amount}</span>`)
                .join(' ');
        }
        nobleDiv.innerHTML = `<div class="noble-header">귀족 (+${noble.prestigePoints}점)</div><div class="noble-reqs">${reqHtml}</div>`;
        nobleAreaDiv.appendChild(nobleDiv);
    });
}

function updatePlayers(players) {
    const myInfoDiv = document.getElementById('my-area').querySelector('#my-info');
    const opponentAreaDiv = document.getElementById('opponent-area');
    myInfoDiv.innerHTML = '';
    opponentAreaDiv.innerHTML = '<h4>상대 플레이어</h4>';

    // 상대 플레이어 수 계산
    const opponents = players.filter(p => p.id !== myPlayerId);
    const opponentCount = opponents.length;

    // 상대 영역을 인원수에 맞춰 그리드로 설정
    opponentAreaDiv.classList.remove('grid-opponents-1', 'grid-opponents-2', 'grid-opponents-3');
    if (opponentCount === 1) {
        opponentAreaDiv.classList.add('grid-opponents-1');
    } else if (opponentCount === 2) {
        opponentAreaDiv.classList.add('grid-opponents-2');
    } else if (opponentCount >= 3) {
        opponentAreaDiv.classList.add('grid-opponents-3');
    }

    players.forEach(player => {
        let totalScore = 0;
        player.purchasedCards.forEach(card => totalScore += card.prestigePoints);
        player.nobles.forEach(noble => totalScore += noble.prestigePoints);
        let noblesInfo = player.nobles.length > 0 ? `귀족: ${player.nobles.length}명` : "";
        let tokensHtml = '<div class="player-tokens">보유 토큰: ';
        const tokenEntries = Object.entries(player.tokens);
        tokensHtml += tokenEntries.length === 0 ? '없음' : tokenEntries.map(([token, count]) => `${token}: ${count}`).join(', ');
        tokensHtml += '</div>';
        const playerInfoHtml = `<div><b>${player.id}</b> | 총 점수: ${totalScore}점 ${noblesInfo}</div>${tokensHtml}`;
        if (player.id === myPlayerId) {
            myInfoDiv.innerHTML = playerInfoHtml;
            myInfoDiv.id = 'my-info';

            // 예약 카드 영역 렌더링
            const reservedTitle = document.createElement('div');
            reservedTitle.className = 'reserved-title';
            reservedTitle.textContent = '예약한 카드';
            const reservedWrap = document.createElement('div');
            reservedWrap.id = 'my-reserved-cards';
            reservedWrap.className = 'reserved-area';

            if (player.reservedCards && player.reservedCards.length > 0) {
                player.reservedCards.forEach(rc => {
                    const rcDiv = document.createElement('div');
                    rcDiv.className = 'reserved-card';
                    let rcCostHtml = Object.entries(rc.cost).map(([token, amount]) => `<div>${token}: ${amount}</div>`).join('');
                    rcDiv.innerHTML = `
                        <div class="card-info"><b>${rc.prestigePoints}점</b></div>
                        <div class="card-info">${rc.gemType}</div>
                        <div class="card-info">${rcCostHtml}</div>
                    `;
                    const buyBtn = document.createElement('button');
                    buyBtn.className = 'buy-reserved-btn';
                    buyBtn.textContent = '예약 카드 구매';
                    buyBtn.addEventListener('click', () => {
                        const isMyTurn = currentGameState && currentGameState.players[currentGameState.currentPlayerIndex].id === myPlayerId;
                        if (!isMyTurn) { alert('당신의 턴이 아닙니다.'); return; }
                        if (confirm(`[${rc.gemType}] 예약 카드를 구매하시겠습니까?`)) {
                            sendGameAction({ playerId: myPlayerId, actionType: 'BUY_CARD', cardId: rc.id });
                        }
                    });
                    const rcContainer = document.createElement('div');
                    rcContainer.className = 'reserved-card-container';
                    rcContainer.appendChild(rcDiv);
                    rcContainer.appendChild(buyBtn);
                    reservedWrap.appendChild(rcContainer);
                });
            } else {
                const empty = document.createElement('div');
                empty.className = 'reserved-empty';
                empty.textContent = '없음';
                reservedWrap.appendChild(empty);
            }

            myInfoDiv.appendChild(reservedTitle);
            myInfoDiv.appendChild(reservedWrap);

            // 내가 보유한 귀족 렌더링
            const myNobleTitle = document.createElement('div');
            myNobleTitle.className = 'my-noble-title';
            myNobleTitle.textContent = '내 귀족';
            const myNobleWrap = document.createElement('div');
            myNobleWrap.className = 'my-noble-area';
            if (player.nobles && player.nobles.length > 0) {
                player.nobles.forEach(noble => {
                    const nobleDiv = document.createElement('div');
                    nobleDiv.className = 'my-noble-tile';
                    let reqHtml = '';
                    if (noble.requiredCards) {
                        reqHtml = Object.entries(noble.requiredCards)
                            .map(([token, amount]) => `<span class="noble-req">${token}: ${amount}</span>`)
                            .join(' ');
                    }
                    nobleDiv.innerHTML = `<div class="noble-header">+${noble.prestigePoints}점</div><div class="noble-reqs">${reqHtml}</div>`;
                    myNobleWrap.appendChild(nobleDiv);
                });
            } else {
                const emptyN = document.createElement('div');
                emptyN.className = 'reserved-empty';
                emptyN.textContent = '없음';
                myNobleWrap.appendChild(emptyN);
            }
            myInfoDiv.appendChild(myNobleTitle);
            myInfoDiv.appendChild(myNobleWrap);
        } else {
            const opponentInfoDiv = document.createElement('div');
            opponentInfoDiv.className = 'opponent-card';
            opponentInfoDiv.dataset.playerId = player.id;
            opponentInfoDiv.innerHTML = playerInfoHtml;
            // 상대 귀족 배지 렌더링
            const oppNoblesWrap = document.createElement('div');
            oppNoblesWrap.className = 'opponent-nobles';
            if (player.nobles && player.nobles.length > 0) {
                player.nobles.forEach(noble => {
                    const badge = document.createElement('span');
                    badge.className = 'noble-badge';
                    badge.title = '귀족 +' + noble.prestigePoints + '점';
                    const reqString = noble.requiredCards
                        ? Object.entries(noble.requiredCards).map(([t, n]) => `${t}:${n}`).join(', ')
                        : '';
                    badge.innerHTML = `+${noble.prestigePoints}<span class="noble-pop">${reqString || '요구조건 없음'}</span>`;
                    oppNoblesWrap.appendChild(badge);
                });
            }
            opponentInfoDiv.appendChild(oppNoblesWrap);
            opponentAreaDiv.appendChild(opponentInfoDiv);
        }
    });
}

// 귀족 방문 감지 및 연출/알림
function handleNobleVisitEffects(prevState, nextState) {
    try {
        const prevPlayers = prevState.players || [];
        const nextPlayers = nextState.players || [];
        const prevNoblesLeft = (prevState.nobles || []).length;
        const nextNoblesLeft = (nextState.nobles || []).length;

        nextPlayers.forEach(np => {
            const pp = prevPlayers.find(p => p.id === np.id);
            const prevCount = pp && pp.nobles ? pp.nobles.length : 0;
            const nextCount = np.nobles ? np.nobles.length : 0;
            if (nextCount > prevCount) {
                // 새로 획득한 귀족 추정(가장 마지막 항목)
                const gained = np.nobles[nextCount - 1];
                const points = gained ? gained.prestigePoints : 3;
                const msg = `${np.id}님이 귀족을 방문했습니다! (+${points}점)`;
                // 내 화면이면 하이라이트
                if (np.id === myPlayerId) {
                    flashElement('#my-info');
                } else {
                    const oppEl = document.querySelector(`.opponent-card[data-player-id='${np.id}']`);
                    if (oppEl) flashElementEl(oppEl);
                }
                // 토스트 알림
                showToast(msg);
            }
        });

        // 귀족 타일 감소 연출(옵션): 변화가 있으면 영역 깜빡임
        if (nextNoblesLeft < prevNoblesLeft) {
            flashElement('#noble-area');
        }
    } catch (e) {
        // 연출 실패는 무시
        console.warn('Noble effect handling failed:', e);
    }
}

function flashElement(selector) {
    const el = document.querySelector(selector);
    if (el) flashElementEl(el);
}

function flashElementEl(el) {
    el.classList.remove('flash');
    // reflow to restart animation
    void el.offsetWidth;
    el.classList.add('flash');
}

// 토스트 알림
function ensureToastContainer() {
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }
    return container;
}

function showToast(message, durationMs = 2500) {
    const container = ensureToastContainer();
    const toast = document.createElement('div');
    toast.className = 'toast';
    toast.textContent = message;
    container.appendChild(toast);
    // 자동 제거
    setTimeout(() => {
        toast.classList.add('toast-hide');
        setTimeout(() => toast.remove(), 300);
    }, durationMs);
}

function updateTurnInfo(gameState) {
    const header = document.querySelector('.game-header > h1');
    if (gameState.players && gameState.players.length > 0) {
        const currentPlayer = gameState.players[gameState.currentPlayerIndex];
        header.innerText = `Splendor - ${currentPlayer.id}님의 턴`;
        const isMyTurn = currentPlayer.id === myPlayerId;
        document.querySelectorAll('#actions button').forEach(button => button.disabled = !isMyTurn);
    }
}

function handleCardClick(card) {
    if (currentGameState.players[currentGameState.currentPlayerIndex].id !== myPlayerId) {
        alert("당신의 턴이 아닙니다."); return;
    }
    // 예약/구매 중 선택 흐름
    const reserveFirst = confirm(`[${card.gemType}] 카드를 예약하시겠습니까?\n(확인: 예약 / 취소: 구매)`);
    if (reserveFirst) {
        // 프론트 사전 검증: 예약 3장 제한 및 GOLD 지급 시 10개 초과 방지
        const me = currentGameState.players.find(p => p.id === myPlayerId);
        const myReservedCount = me && me.reservedCards ? me.reservedCards.length : 0;
        if (myReservedCount >= 3) {
            alert('예약은 최대 3장까지 가능합니다.');
            return;
        }

        // 은행에 GOLD가 있을 때만 토큰 상한(+1) 사전 확인
        const bankGold = currentGameState.bank && (currentGameState.bank.GOLD || currentGameState.bank['GOLD']) || 0;
        if (bankGold > 0) {
            const myTokenTotal = me ? Object.values(me.tokens || {}).reduce((a, b) => a + b, 0) : 0;
            if (myTokenTotal + 1 > 10) {
                alert(`황금 토큰을 받으면 보유 토큰이 10개를 초과합니다. (현재: ${myTokenTotal}, GOLD: +1)`);
                return;
            }
        }
        // 예약 수행
        sendGameAction({ playerId: myPlayerId, actionType: "RESERVE_CARD", cardId: card.id });
        return;
    }
    // 예약을 선택하지 않으면 구매 여부 확인
    if (confirm(`[${card.gemType}] 카드를 구매하시겠습니까?`)) {
        sendGameAction({ playerId: myPlayerId, actionType: "BUY_CARD", cardId: card.id });
    }
}

function sendGameAction(actionPayload) {
    const message = { type: 'GAME_ACTION', gameId: gameId, payload: actionPayload };
    socket.send(JSON.stringify(message));
}

function sendRestartGame() {
    const message = { type: 'RESTART_GAME', gameId: gameId };
    socket.send(JSON.stringify(message));
}

document.addEventListener('DOMContentLoaded', () => {
    console.log(`게임 ID [${gameId}]에 플레이어 [${myPlayerId}]로 참여합니다.`);
    updateGameBoard(initialGameState);

    document.getElementById('confirm-take-tokens-btn').addEventListener('click', () => {
        const isMyTurn = currentGameState && currentGameState.players[currentGameState.currentPlayerIndex].id === myPlayerId;
        if (!isMyTurn) { 
            alert("당신의 턴이 아닙니다."); 
            return; 
        }
        
        if (selectedTokens.length === 0) { 
            alert("토큰을 선택하세요."); 
            return; 
        }
        
        // GOLD 선택 방지(안전망)
        if (selectedTokens.some(t => t === 'GOLD')) {
            alert('황금 토큰(GOLD)은 직접 가져갈 수 없습니다.');
            return;
        }
        
        // 스플렌더 토큰 선택 규칙 검증
        if (selectedTokens.length === 2) {
            // 같은 색깔 2개인지 확인
            if (selectedTokens[0] !== selectedTokens[1]) {
                alert("2개의 토큰을 가져가려면 같은 색깔이어야 합니다.");
                return;
            }
        } else if (selectedTokens.length === 3) {
            // 서로 다른 색깔 3개인지 확인
            const uniqueTokens = new Set(selectedTokens);
            if (uniqueTokens.size !== 3) {
                alert("3개의 토큰을 가져가려면 모두 다른 색깔이어야 합니다.");
                return;
            }
        } else {
            // 1개 또는 3개 초과는 불가능
            alert("토큰은 같은 색깔 2개 또는 서로 다른 색깔 3개만 선택할 수 있습니다.");
            return;
        }
        
        // 사전 검증: 보유 토큰 상한 10개 초과 금지
        const me = currentGameState.players.find(p => p.id === myPlayerId);
        const myTokenTotal = me ? Object.values(me.tokens || {}).reduce((a, b) => a + b, 0) : 0;
        if (myTokenTotal + selectedTokens.length > 10) {
            alert(`보유 토큰이 10개를 초과할 수 없습니다. (현재: ${myTokenTotal}, 추가: ${selectedTokens.length})`);
            return;
        }
        
        sendGameAction({ playerId: myPlayerId, actionType: "TAKE_TOKENS", tokens: selectedTokens });
        clearTokenSelection();
    });

    const clearBtn = document.createElement('button');
    clearBtn.id = 'clear-selection-btn';
    clearBtn.textContent = '선택 취소';
    clearBtn.style.display = 'none';
    clearBtn.addEventListener('click', clearTokenSelection);
    document.getElementById('actions').appendChild(clearBtn);
});

// 게임 종료 모달
function ensureGameOverModal() {
    let modal = document.getElementById('gameover-modal');
    if (!modal) {
        modal = document.createElement('div');
        modal.id = 'gameover-modal';
        modal.className = 'gameover-modal hidden';
        modal.innerHTML = `
            <div class="gameover-dialog">
                <div class="gameover-title">게임 종료</div>
                <div class="gameover-body" id="gameover-body"></div>
                <div class="gameover-actions">
                    <button id="restart-btn">다시 시작</button>
                    <button id="close-gameover-btn">닫기</button>
                </div>
            </div>
        `;
        document.body.appendChild(modal);
        modal.querySelector('#close-gameover-btn').addEventListener('click', () => modal.classList.add('hidden'));
        modal.querySelector('#restart-btn').addEventListener('click', () => {
            sendRestartGame();
            modal.classList.add('hidden');
        });
    }
    return modal;
}

function showGameOverModal(gameState) {
    const modal = ensureGameOverModal();
    const body = modal.querySelector('#gameover-body');
    const winner = gameState.winnerId;
    const scores = gameState.finalScores || {};
    const rows = Object.entries(scores)
        .sort((a,b) => b[1]-a[1])
        .map(([pid, sc]) => `<div class="score-row${pid===winner?' winner':''}">${pid}: <b>${sc}점</b></div>`)
        .join('');
    body.innerHTML = `<div class="winner-line">승자: <b>${winner}</b></div>${rows}`;
    modal.classList.remove('hidden');
}