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

/**
 * REST Controller for managing game guess evaluations.
 * <p>
 * This controller handles HTTP requests related to game guesses and provides
 * endpoints for evaluating user guesses against the daily puzzle target.
 * It uses a strategy pattern to support different game evaluation rules based
 * on the game type.
 * </p>
 * 
 * @author Franklin Yin
 * @version 1.0
 * @see GameEvaluator
 * @see GameEntity
 * @see GuessRequest
 * @see GuessResult
 */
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

    /**
     * Evaluates a user's guess against the daily puzzle target.
     * <p>
     * This endpoint processes a guess request by:
     * <ol>
     *   <li>Retrieving the current day's puzzle target from the database</li>
     *   <li>Constructing a GameEntity from the user's guess request</li>
     *   <li>Validating that the guess matches the current puzzle (game ID check)</li>
     *   <li>Using the appropriate evaluator strategy to evaluate the guess</li>
     *   <li>Returning the evaluation result to the client</li>
     * </ol>
     * </p>
     * 
     * @param request the {@code GuessRequest} containing the user's guess data and game type
     * @return a {@code ResponseEntity} containing the {@code GuessResult} with evaluation details
     * @throws ResponseStatusException with HTTP 400 (Bad Request) if the guess's game ID does not
     *         match the current day's puzzle target ID, indicating the client's game state is outdated
     * 
     * @see GuessRequest
     * @see GuessResult
     * @see GameEvaluator
     */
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
