package com.lingo.strategy.impl;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.lingo.dto.GuessRequest;
import com.lingo.dto.GuessResult;
import com.lingo.model.GameEntity;
import com.lingo.strategy.GameEvaluator;

@Component
public class BigOMatcherEvaluator implements GameEvaluator {

    // Ranked from fastest/most efficient (index 0) to slowest/least efficient.
    private static final List<String> COMPLEXITY_RANKS = Arrays.asList(
            "O(1)", 
            "O(log n)", 
            "O(n)", 
            "O(n log n)", 
            "O(n^2)", 
            "O(n^3)", 
            "O(2^n)", 
            "O(n!)"
    );

    @Override
    public int getGameType() {
        return 1; // ID for Big-O Matcher
    }

    @Override
    public GuessResult evaluate(GuessRequest request, GameEntity target, GameEntity guess) {
        Map<String, String> evaluations = new HashMap<>();
        boolean isWin = true;

        Map<String, String> targetAttrs = target.getAttributes();
        Map<String, String> guessAttrs = guess.getAttributes();

        for (Map.Entry<String, String> entry : guessAttrs.entrySet()) {
            String key = entry.getKey();
            String guessVal = entry.getValue();
            String targetVal = targetAttrs.get(key);

            if (targetVal == null) continue;

            if (targetVal.equalsIgnoreCase(guessVal)) {
                evaluations.put(key, "correct"); // The attributeis an exact match
            } else {
                isWin = false;
                
                // If the attribute is a complexity, provide directional feedback
                if (key.contains("Complexity")) {
                    evaluations.put(key, evaluateComplexity(guessVal, targetVal));
                }
                else {
                    evaluations.put(key, "incorrect"); // Complete mismatch (Gray)
                }
            }
        }

        // Assuming you pass the human-readable name in the attributes map, 
        // otherwise fallback to the raw ID.
        String guessName = guessAttrs.getOrDefault("Name", guess.getGameId());

        return new GuessResult(guessName, evaluations, guessAttrs, isWin);
    }

    /**
     * Compares the guess complexity against the target to provide directional feedback.
     */
    private String evaluateComplexity(String guessVal, String targetVal) {
        int guessRank = getRank(guessVal);
        int targetRank = getRank(targetVal);

        if (guessRank == -1 || targetRank == -1) {
            return "incorrect"; // Unrecognized notation
        }

        // If the target has a LOWER rank index, it is faster/more efficient
        if (targetRank < guessRank) {
            return "faster";
        } else {
            return "slower";
        }
    }

    private int getRank(String complexity) {
        String normalizedInput = complexity.replaceAll("\\s+", "").toLowerCase();
        for (int i = 0; i < COMPLEXITY_RANKS.size(); i++) {
            if (COMPLEXITY_RANKS.get(i).replaceAll("\\s+", "").toLowerCase().equals(normalizedInput)) {
                return i;
            }
        }
        return -1;
    }
}