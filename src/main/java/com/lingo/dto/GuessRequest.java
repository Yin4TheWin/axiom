package com.lingo.dto;

import java.util.Map;

/**
 * Data Transfer Object representing a user's guess request.
 * <p>
 * This DTO captures the user's guess input including the game type, game ID, and
 * guess attributes. It is used to transfer guess data from the client to the server.
 * </p>
 * 
 * @author Franklin Yin
 * @version 1.0
 * @see com.lingo.model.GameEntity
 * @see GuessResult
 */
public class GuessRequest {
    private int gameType;
    private String gameId;
    private Map<String, String> attributes;
    
    /**
     * Gets the game type of this guess.
     * 
     * @return the game type identifier
     */
    public int getGameType() {
        return gameType;
    }

    /**
     * Gets the attributes of this guess.
     * <p>
     * The attributes are a map of string key-value pairs representing the user's guess data
     * such as puzzle words or other game-specific inputs.
     * </p>
     * 
     * @return a map of guess attributes
     */
    public Map<String, String> getAttributes() {
        return attributes;
    }

    /**
     * Gets the unique identifier of the game this guess belongs to.
     * <p>
     * Used to validate that the guess matches the current day's puzzle.
     * </p>
     * 
     * @return the game ID
     */
    public String getGameId() {
        return gameId;
    }
}
