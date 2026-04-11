package com.lingo.strategy.impl;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

import com.lingo.dto.GuessRequest;
import com.lingo.dto.GuessResult;
import com.lingo.model.GameEntity;
import com.lingo.strategy.GameEvaluator;

/**
 * Abstract base class for game evaluators using a higher/lower comparison strategy.
 * 
 * This class provides a generic framework for evaluating player guesses against target values
 * in game variants that require attribute-by-attribute comparison. Subclasses define custom
 * comparators for specific attributes to implement game-specific logic.
 * 
 * <p>The evaluation process:</p>
 * <ol>
 *   <li>Compares each guessed attribute against the target attribute</li>
 *   <li>Marks exact matches as "correct"</li>
 *   <li>For mismatches, applies custom comparators (if available) to evaluate whether
 *       the guess is "higher", "lower", or "incorrect"</li>
 *   <li>Returns a detailed result with all attribute evaluations and win status</li>
 * </ol>
 * 
 * @author Franklin Yin
 */
public abstract class HigherLowerGenericEvaluator implements GameEvaluator {
    /**
     * Returns a map of attribute-specific comparators for custom evaluation logic.
     * 
     * Subclasses can override this method to provide custom comparators for attributes
     * that require special comparison rules. Each comparator takes a target value and a guess value
     * and returns an integer indicating the relationship:
     * <ul>
     *   <li>&lt; 0 if the guess is "lower" than target</li>
     *   <li>&gt; 0 if the guess is "higher" than target</li>
     *   <li>0 if the comparison is inconclusive or invalid</li>
     * </ul>
     * 
     * <p>By default, returns an empty map (no custom comparators), causing all mismatches
     * to be marked as "incorrect".</p>
     * 
     * @return a map of attribute keys to their corresponding comparators;
     *         an empty map if no custom comparators are needed
     */
    protected Map<String, Comparator<String>> getAttributeComparators() {
        return Collections.emptyMap();
    }

    /**
     * Evaluates a player's guess against a target game entity.
     * 
     * This method compares all attributes in the guess against the corresponding attributes
     * in the target, using custom comparators (from {@code getAttributeComparators()}) for
     * attributes that require special evaluation logic.
     * 
     * <p><b>Evaluation rules:</b></p>
     * <ul>
     *   <li>If guess attribute equals target attribute (case-insensitive), result is "correct"</li>
     *   <li>If a custom comparator exists for the attribute:
     *     <ul>
     *       <li>Returns &lt; 0 → result is "lower"</li>
     *       <li>Returns &gt; 0 → result is "higher"</li>
     *       <li>Returns 0 → result is "incorrect"</li>
     *     </ul>
     *   </li>
     *   <li>If no custom comparator exists, result is "incorrect"</li>
     * </ul>
     * 
     * <p>The guess is marked as a win only if all attributes evaluate to "correct".</p>
     * 
     * @param request the player's guess request (used to identify the game context)
     * @param target the target game entity containing correct attribute values
     * @param guess the player's guessed game entity with attribute values to evaluate
     * @return a {@link GuessResult} containing per-attribute evaluations, guess details, and win status
     */
    @Override
    public GuessResult evaluate(GuessRequest request, GameEntity target, GameEntity guess) {
        Map<String, String> evaluations = new HashMap<>();
        boolean isWin = true;

        Map<String, String> targetAttrs = target.getAttributes();
        Map<String, String> guessAttrs = guess.getAttributes();
        Map<String, Comparator<String>> comparators = getAttributeComparators();

        for (Map.Entry<String, String> entry : guessAttrs.entrySet()) {
            String key = entry.getKey();
            String guessVal = entry.getValue();
            String targetVal = targetAttrs.get(key);

            if (targetVal == null) continue;

            if (targetVal.equalsIgnoreCase(guessVal)) {
                evaluations.put(key, "correct");
            } else {
                isWin = false;
                if (comparators.containsKey(key)) {
                    int result = comparators.get(key).compare(targetVal, guessVal);
                    if (result < 0) evaluations.put(key, "lower");
                    else if (result > 0) evaluations.put(key, "higher");
                    else evaluations.put(key, "incorrect");
                } else {
                    evaluations.put(key, "incorrect");
                }
            }
        }

        String guessName = guessAttrs.getOrDefault("Name", guess.getGameId());
        return new GuessResult(guessName, evaluations, guessAttrs, isWin);
    }
}