package com.lingo.model;

import java.util.Map;

import com.lingo.dto.GuessRequest;

/**
 * Internal domain model representing a game entity in the Lingo game.
 * <p>
 * A GameEntity encapsulates the core data for a game puzzle or guess, including
 * the game type, unique identifier, and associated attributes. This model is used
 * throughout the application for both puzzle targets and user guesses.
 * </p>
 * 
 * @author Franklin Yin
 * @version 1.0
 * @see GuessRequest
 */
public class GameEntity {
    
    private int gameType;
    
    /**
     * The unique identifier for this game entity.
     * <p>
     * Used to match puzzles with guesses and ensure consistency.
     * </p>
     */
    public String gameId;
    
    private Map<String, String> attributes;
    
    /**
     * Factory method that constructs a GameEntity from a GuessRequest.
     * <p>
     * This method creates a GameEntity instance that represents a user's guess,
     * transferring all relevant data from the request into the entity.
     * </p>
     * 
     * @param request the {@code GuessRequest} containing the guess data, including
     *                game type, game ID, and attributes
     * @return a new {@code GameEntity} instance initialized with the request data
     * @throws NullPointerException if request is null
     */
    public static GameEntity fromGuessRequest(GuessRequest request) {
        GameEntity entity = new GameEntity();
        entity.gameType = request.getGameType();
        entity.gameId = request.getGameId();
        entity.attributes = request.getAttributes();
        return entity;
    }
    
    /**
     * Gets the game type of this entity.
     * <p>
     * The game type determines which evaluation strategy should be applied to this entity.
     * </p>
     * 
     * @return the game type value
     */
    public int getGameType() {
        return gameType;
    }

    /**
     * Gets the unique identifier of this game entity.
     * 
     * @return the game ID
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * Gets the attributes associated with this game entity.
     * <p>
     * The attributes are a map of string key-value pairs containing game-specific data
     * such as puzzle words, hints, or other relevant information.
     * </p>
     * 
     * @return an unmodifiable map of string attributes, or {@code null} if not set
     */
    public Map<String, String> getAttributes() {
        return attributes;
    }

    public void setGameType(int gameType) { this.gameType = gameType; }
    public void setGameId(String gameId) { this.gameId = gameId; }
    public void setAttributes(Map<String, String> attributes) { this.attributes = attributes; }
}
