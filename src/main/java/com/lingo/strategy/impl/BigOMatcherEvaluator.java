package com.lingo.strategy.impl;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class BigOMatcherEvaluator extends HigherLowerGenericEvaluator {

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
        return 1;
    }

    @Override
    protected Map<String, Comparator<String>> getAttributeComparators() {
        Map<String, Comparator<String>> comparators = new HashMap<>();
        
        Comparator<String> complexityComparator = (targetVal, guessVal) -> {
            int targetRank = getRank(targetVal);
            int guessRank = getRank(guessVal);
            
            // If unrecognized, returning 0 triggers an 'incorrect' default evaluation
            if (targetRank == -1 || guessRank == -1) return 0;
            
            return Integer.compare(targetRank, guessRank);
        };

        // Attach the comparator to time and space complexity
        comparators.put("Time Complexity", complexityComparator);
        comparators.put("Space Complexity", complexityComparator);
        
        return comparators;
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