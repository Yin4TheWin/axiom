package com.lingo.factory;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.lingo.strategy.GameEvaluator;

/**
 * Factory for retrieving the appropriate GameEvaluator based on game type.
 * <p>
 * This factory manages different evaluation strategies for different game types,
 * providing a single point of access to get the correct evaluator for a given game.
 * </p>
 * 
 * @author Franklin Yin
 * @version 1.0
 * @see GameEvaluator
 */
@Service
public class EvaluatorFactory {

    private final Map<Integer, GameEvaluator> evaluators;

    /**
     * Constructs an EvaluatorFactory with a list of available evaluators.
     * <p>
     * Each evaluator is registered by its game type for later retrieval.
     * </p>
     * 
     * @param evaluatorList the list of available {@code GameEvaluator} implementations
     */
    public EvaluatorFactory(List<GameEvaluator> evaluatorList) {
        // Automatically maps the gameType integer (1, 2) to the correct implementation
        this.evaluators = evaluatorList.stream()
                .collect(Collectors.toMap(GameEvaluator::getGameType, Function.identity()));
    }

    /**
     * Retrieves the evaluator for the specified game type.
     * 
     * @param gameType the game type identifier
     * @return the {@code GameEvaluator} for the specified game type
     * @throws IllegalArgumentException if no evaluator is registered for the specified game type
     */
    public GameEvaluator getEvaluator(int gameType) {
        GameEvaluator evaluator = evaluators.get(gameType);
        if (evaluator == null) {
            throw new IllegalArgumentException("Unsupported game type: " + gameType);
        }
        return evaluator;
    }
}
