package com.splendor.hong.web.controller;

import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable; // import가 필요합니다.
import org.springframework.web.bind.annotation.RequestParam;

import com.splendor.hong.domain.Player;
import com.splendor.hong.web.service.LobbyManager;
import com.splendor.hong.web.service.SplendorGameDataRepository;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class GameViewController {

    private final SplendorGameDataRepository gameDataRepository;
    private final LobbyManager lobbyManager;

    @GetMapping("/")
    public String homePage() {
        return "index";
    }

    @GetMapping("/lobby")
    public String lobbyPage(@RequestParam("playerId") String playerId, Model model, HttpSession session) {
        String myPlayerId = playerId.trim();
        session.setAttribute("playerId", myPlayerId);

        model.addAttribute("myPlayerId", myPlayerId);
        model.addAttribute("players", lobbyManager.getPlayerIds().stream().map(Player::new).collect(Collectors.toList()));
        return "lobby";
    }

    @GetMapping("/game/{gameId}")
    public String gamePage(@PathVariable("gameId") String gameId, Model model, HttpSession session) throws Exception {
        var gameDataOptional = gameDataRepository.findById(gameId);
        if (gameDataOptional.isEmpty()) {
            return "redirect:/lobby";
        }

        String myPlayerId = (String) session.getAttribute("playerId");
        if (myPlayerId == null) {
            return "redirect:/";
        }

        model.addAttribute("initialGameState", gameDataOptional.get().getGameStateJson());
        model.addAttribute("myPlayerId", myPlayerId);
        model.addAttribute("gameId", gameId);
        return "game";
    }
}