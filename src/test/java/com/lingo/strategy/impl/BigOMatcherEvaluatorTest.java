package com.lingo.strategy.impl;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.lingo.dto.GuessRequest;
import com.lingo.dto.GuessResult;
import com.lingo.model.GameEntity;

@DisplayName("BigOMatcherEvaluator Tests")
class BigOMatcherEvaluatorTest {

    private BigOMatcherEvaluator evaluator;
    private GameEntity targetGame;
    private GameEntity guessGame;
    private GuessRequest guessRequest;

    @BeforeEach
    void setUp() {
        evaluator = new BigOMatcherEvaluator();
        guessRequest = mock(GuessRequest.class);
    }

    // ============ getGameType Tests ============

    @Test
    @DisplayName("getGameType should return 1 for Big-O Matcher")
    void testGetGameType() {
        assertEquals(1, evaluator.getGameType());
    }

    // ============ evaluate - Exact Match Tests ============

    @Test
    @DisplayName("evaluate should return correct when all attributes match")
    void testEvaluateWithExactMatch() {
        // Setup
        targetGame = createGameEntity("linear", "O(n)", "LinearSearch");
        guessGame = createGameEntity("linear", "O(n)", "LinearSearch");

        // Execute
        GuessResult result = evaluator.evaluate(guessRequest, targetGame, guessGame);

        // Assert
        assertTrue(result.isWin());
        assertEquals("correct", result.getEvaluation().get("Time Complexity"));
        assertEquals("correct", result.getEvaluation().get("Name"));
    }

    @Test
    @DisplayName("evaluate should be case-insensitive for attribute matching")
    void testEvaluateWithCaseInsensitiveMismatch() {
        // Setup
        targetGame = createGameEntity("linear", "O(n)", "LinearSearch");
        guessGame = createGameEntity("LINEAR", "O(N)", "LINEARSEARCH");

        // Execute
        GuessResult result = evaluator.evaluate(guessRequest, targetGame, guessGame);

        // Assert
        assertTrue(result.isWin());
        assertEquals("correct", result.getEvaluation().get("Time Complexity"));
    }

    // ============ evaluate - Complexity Mismatch Tests ============

    @Test
    @DisplayName("evaluate should return 'lower' when guess complexity is higher than target")
    void testEvaluateComplexitylower() {
        // Setup: Target is O(n), Guess is O(n^2) - guess is higher, so hint is "lower"
        targetGame = createGameEntity("linear", "O(n)", "LinearSearch");
        guessGame = createGameEntity("quadratic", "O(n^2)", "BubbleSort");

        // Execute
        GuessResult result = evaluator.evaluate(guessRequest, targetGame, guessGame);

        // Assert
        assertFalse(result.isWin());
        assertEquals("lower", result.getEvaluation().get("Time Complexity"));
    }

    @Test
    @DisplayName("evaluate should return 'higher' when guess complexity is lower than target")
    void testEvaluateComplexityhigher() {
        // Setup: Target is O(n^2), Guess is O(log n) - guess is lower, so hint is "higher"
        targetGame = createGameEntity("quadratic", "O(n^2)", "BubbleSort");
        guessGame = createGameEntity("logarithmic", "O(log n)", "BinarySearch");

        // Execute
        GuessResult result = evaluator.evaluate(guessRequest, targetGame, guessGame);

        // Assert
        assertFalse(result.isWin());
        assertEquals("higher", result.getEvaluation().get("Time Complexity"));
    }

    // ============ evaluate - Non-Complexity Mismatch Tests ============

    @Test
    @DisplayName("evaluate should return 'incorrect' for non-complexity attribute mismatch")
    void testEvaluateNonComplexityMismatch() {
        // Setup
        targetGame = createGameEntity("linear", "O(n)", "LinearSearch");
        guessGame = createGameEntity("quadratic", "O(n)", "BubbleSort");

        // Execute
        GuessResult result = evaluator.evaluate(guessRequest, targetGame, guessGame);

        // Assert
        assertFalse(result.isWin());
        assertEquals("correct", result.getEvaluation().get("Time Complexity"));
        assertEquals("incorrect", result.getEvaluation().get("Type"));
    }

    // ============ evaluate - Unrecognized Complexity Tests ============

    @Test
    @DisplayName("evaluate should return 'incorrect' for unrecognized complexity notation")
    void testEvaluateWithUnrecognizedComplexity() {
        // Setup
        targetGame = createGameEntity("linear", "O(n)", "LinearSearch");
        guessGame = createGameEntity("unknown", "O(unknown)", "Unknown");

        // Execute
        GuessResult result = evaluator.evaluate(guessRequest, targetGame, guessGame);

        // Assert
        assertFalse(result.isWin());
        assertEquals("incorrect", result.getEvaluation().get("Time Complexity"));
    }

    // ============ evaluate - Missing Target Attribute Tests ============

    @Test
    @DisplayName("evaluate should skip attributes that don't exist in target")
    void testEvaluateWithMissingTargetAttribute() {
        // Setup
        Map<String, String> targetAttrs = new HashMap<>();
        targetAttrs.put("Time Complexity", "O(n)");

        Map<String, String> guessAttrs = new HashMap<>();
        guessAttrs.put("Time Complexity", "O(n)");
        guessAttrs.put("ExtraAttribute", "someValue");

        targetGame = mock(GameEntity.class);
        when(targetGame.getAttributes()).thenReturn(targetAttrs);
        when(targetGame.getGameId()).thenReturn("target");

        guessGame = mock(GameEntity.class);
        when(guessGame.getAttributes()).thenReturn(guessAttrs);
        when(guessGame.getGameId()).thenReturn("guess");

        // Execute
        GuessResult result = evaluator.evaluate(guessRequest, targetGame, guessGame);

        // Assert
        assertTrue(result.isWin());
        assertFalse(result.getEvaluation().containsKey("ExtraAttribute"));
    }

    // ============ evaluate - Whitespace Handling Tests ============

    @Test
    @DisplayName("evaluate should handle complexity with whitespace variations")
    void testEvaluateWithWhespaceInComplexity() {
        // Setup
        targetGame = createGameEntity("linear", "O(n)", "LinearSearch");
        guessGame = createGameEntity("linear", "O ( n )", "LinearSearch");

        // Execute
        GuessResult result = evaluator.evaluate(guessRequest, targetGame, guessGame);

        // Assert - Whitespace differences cause the raw equalsIgnoreCase to fail, 
        // but getRank normalizes them, so they compare as equal complexity -> "incorrect"
        assertFalse(result.isWin());
        assertEquals("incorrect", result.getEvaluation().get("Time Complexity"));
    }

    // ============ evaluate - All Complexity Levels Tests ============

    @Test
    @DisplayName("evaluate should correctly rank O(1) as lower than all others")
    void testEvaluateConstantVsLinear() {
        targetGame = createGameEntity("constant", "O(1)", "Lookup");
        guessGame = createGameEntity("linear", "O(n)", "LinearSearch");

        GuessResult result = evaluator.evaluate(guessRequest, targetGame, guessGame);

        assertFalse(result.isWin());
        assertEquals("lower", result.getEvaluation().get("Time Complexity"));
    }

    @Test
    @DisplayName("evaluate should correctly rank O(n!) as slowest")
    void testEvaluateFactorialAsSlowes() {
        targetGame = createGameEntity("factorial", "O(n!)", "PermutationGeneration");
        guessGame = createGameEntity("exponential", "O(2^n)", "ExponentialAlgo");

        GuessResult result = evaluator.evaluate(guessRequest, targetGame, guessGame);

        assertFalse(result.isWin());
        assertEquals("higher", result.getEvaluation().get("Time Complexity"));
    }

    // ============ evaluate - Result Object Tests ============

    @Test
    @DisplayName("evaluate should return GuessResult with guess name from attributes")
    void testEvaluateResultContainsGuessName() {
        // Setup
        targetGame = createGameEntity("linear", "O(n)", "LinearSearch");
        guessGame = createGameEntity("linear", "O(n)", "LinearSearch");

        // Execute
        GuessResult result = evaluator.evaluate(guessRequest, targetGame, guessGame);

        // Assert
        assertEquals("LinearSearch", result.getGuessName());
    }

    @Test
    @DisplayName("evaluate should use gameId as fallback when Name attribute is missing")
    void testEvaluateResultUsesGameIdAsFallback() {
        // Setup
        Map<String, String> targetAttrs = new HashMap<>();
        targetAttrs.put("Time Complexity", "O(n)");

        Map<String, String> guessAttrs = new HashMap<>();
        guessAttrs.put("Time Complexity", "O(n)");

        targetGame = mock(GameEntity.class);
        when(targetGame.getAttributes()).thenReturn(targetAttrs);

        guessGame = mock(GameEntity.class);
        when(guessGame.getAttributes()).thenReturn(guessAttrs);
        when(guessGame.getGameId()).thenReturn("algo123");

        // Execute
        GuessResult result = evaluator.evaluate(guessRequest, targetGame, guessGame);

        // Assert
        assertEquals("algo123", result.getGuessName());
    }

    // ============ Helper Methods ============

    /**
     * Creates a mock GameEntity with the given attributes
     */
    private GameEntity createGameEntity(String type, String complexity, String name) {
        Map<String, String> attributes = new HashMap<>();
        attributes.put("Type", type);
        attributes.put("Time Complexity", complexity);
        attributes.put("Name", name);

        GameEntity game = mock(GameEntity.class);
        when(game.getAttributes()).thenReturn(attributes);
        when(game.getGameId()).thenReturn(name);

        return game;
    }
}
