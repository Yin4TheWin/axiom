package com.lingo.dto;

import java.util.Map;

public class GuessRequest {
    private int gameType;
    private String gameId;
    private Map<String, String> attributes;
    
    public int getGameType() {
        return gameType;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    public String getGameId() {
        return gameId;
    }
}
