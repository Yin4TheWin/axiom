package com.lingo.dto;

import java.util.Map;

/**
 * Data Transfer Object representing the result of a guess evaluation.
 * <p>
 * This DTO carries the evaluation outcome sent to the client, including the guess name,
 * evaluation details, attributes, and whether the guess was correct.
 * </p>
 * 
 * @author Franklin Yin
 * @version 1.0
 * @see com.lingo.model.GameEntity
 * @see GuessRequest
 */
public class GuessResult {
    private final String guessName;
    private final Map<String, String> evaluation;
    private final Map<String, String> attributes;
    private final boolean isWin;

    /**
     * Constructs a GuessResult with evaluation details.
     * 
     * @param guessName the name or identifier of the guess
     * @param evaluation a map of evaluation details indicating how the guess performed
     * @param attributes the attributes of the guess entity
     * @param isWin whether the guess is correct
     */
    public GuessResult(String guessName, Map<String, String> evaluation, Map<String, String> attributes, boolean isWin) {
        this.guessName = guessName;
        this.evaluation = evaluation;
        this.attributes = attributes;
        this.isWin = isWin;
    }

    /**
     * Gets the name or identifier of the guess.
     * 
     * @return the guess name
     */
    public String getGuessName() {
        return guessName;
    }

    /**
     * Gets the evaluation details for this guess.
     * <p>
     * The evaluation is a map of string key-value pairs indicating how well each aspect
     * of the guess matched the target.
     * </p>
     * 
     * @return a map of evaluation results
     */
    public Map<String, String> getEvaluation() {
        return evaluation;
    }

    /**
     * Gets the attributes of the guess.
     * 
     * @return a map of guess attributes
     */
    public Map<String, String> getAttributes() {
        return attributes;
    }

    /**
     * Checks if the guess is correct.
     * 
     * @return {@code true} if the guess is correct, {@code false} otherwise
     */
    public boolean isWin() {
        return isWin;
    }
}
