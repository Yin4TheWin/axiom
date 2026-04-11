package com.lingo.model;

import java.util.Map;

import com.lingo.dto.GuessRequest;

// Internal Domain Model
public class GameEntity {
    private int gameType;
    public String gameId;
    private Map<String, String> attributes;
    
    /**
     * Constructs a GameEntity from a GuessRequest.
     * <p>
     * This factory method creates a GameEntity that represents the user's guess,
     * initialized with the game type and attributes from the request.
     * </p>
     * 
     * @param request the {@code GuessRequest} containing the guess data
     * @return a new {@code GameEntity} with the data from the request
     * @throws NullPointerException if request is null
     */
    public static GameEntity fromGuessRequest(GuessRequest request) {
        GameEntity entity = new GameEntity();
        entity.gameType = request.getGameType();
        entity.gameId = request.getGameId();
        entity.attributes = request.getAttributes();
        return entity;
    }
    
    public int getGameType() {
        return gameType;
    }

    public String getGameId() {
        return gameId;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }
}
