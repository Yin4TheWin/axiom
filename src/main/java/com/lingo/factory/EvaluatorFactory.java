package com.lingo.factory;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.lingo.strategy.GameEvaluator;

@Service
public class EvaluatorFactory {

    private final Map<Integer, GameEvaluator> evaluators;

    public EvaluatorFactory(List<GameEvaluator> evaluatorList) {
        // Automatically maps the gameType integer (1, 2) to the correct implementation
        this.evaluators = evaluatorList.stream()
                .collect(Collectors.toMap(GameEvaluator::getGameType, Function.identity()));
    }

    public GameEvaluator getEvaluator(int gameType) {
        GameEvaluator evaluator = evaluators.get(gameType);
        if (evaluator == null) {
            throw new IllegalArgumentException("Unsupported game type: " + gameType);
        }
        return evaluator;
    }
}
