package com.lingo.strategy;

import com.lingo.dto.GuessRequest;
import com.lingo.dto.GuessResult;
import com.lingo.model.GameEntity;

/**
 * Strategy interface for evaluating game guesses.
 * <p>
 * Implementations of this interface define the evaluation rules for a specific game type.
 * Each evaluator is responsible for comparing a guess against a target and producing
 * a result that indicates how well the guess matches the target.
 * </p>
 * 
 * @author Franklin Yin
 * @version 1.0
 * @see GameEntity
 * @see GuessRequest
 * @see GuessResult
 */
public interface GameEvaluator {
    
    /**
     * Returns the game type ID that this evaluator handles.
     * <p>
     * This ID is used by the factory to determine which evaluator to use
     * for a given {@link GameEntity}.
     * </p>
     * 
     * @return the game type ID (e.g., 1 or 2)
     * @see com.lingo.factory.EvaluatorFactory
     * @see GameEntity#getGameType()
     */
    int getGameType(); 
    
    /**
     * Evaluates a guess against a target and produces an evaluation result.
     * <p>
     * This method contains the core logic for comparing the guess with the target
     * based on this evaluator's game rules.
     * </p>
     * 
     * @param request the {@code GuessRequest} containing the user's input
     * @param target the {@link GameEntity} representing the correct answer
     * @param guess the {@link GameEntity} representing the user's guess
     * @return a {@code GuessResult} containing the evaluation details
     */
    GuessResult evaluate(GuessRequest request, GameEntity target, GameEntity guess);
}
