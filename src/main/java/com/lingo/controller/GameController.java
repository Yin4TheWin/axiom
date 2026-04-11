package com.lingo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.lingo.dto.GuessRequest;
import com.lingo.dto.GuessResult;
import com.lingo.factory.EvaluatorFactory;
import com.lingo.model.GameEntity;
import com.lingo.service.DatabaseService;
import com.lingo.strategy.GameEvaluator;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "*")
public class GameController {

    private final EvaluatorFactory evaluatorFactory;
    private final DatabaseService databaseService;

    public GameController(EvaluatorFactory evaluatorFactory, DatabaseService databaseService) {
        this.evaluatorFactory = evaluatorFactory;
        this.databaseService = databaseService;
    }

    @PostMapping("/guess")
    public ResponseEntity<GuessResult> evaluateGuess(@RequestBody GuessRequest request) {
    
        GameEntity target = databaseService.getDailyTarget();
        GameEntity guess = GameEntity.fromGuessRequest(request);

        if (!target.getGameId().equals(guess.getGameId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Your game is outdated! Please refresh the page to see the new game.");
        }

        GameEvaluator evaluator = evaluatorFactory.getEvaluator(guess.getGameType());
        GuessResult result = evaluator.evaluate(request, target, guess);

        return ResponseEntity.ok(result);
    }
}
