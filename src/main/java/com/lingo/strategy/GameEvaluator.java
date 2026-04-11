package com.lingo.strategy;

import com.lingo.dto.GuessRequest;
import com.lingo.dto.GuessResult;
import com.lingo.model.GameEntity;

public interface GameEvaluator {
    // Defines which game type ID this evaluator handles (e.g., 1 or 2)
    int getGameType(); 
    
    // The core logic for evaluating a guess against a target
    GuessResult evaluate(GuessRequest request, GameEntity target, GameEntity guess);
}
