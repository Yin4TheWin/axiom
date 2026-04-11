package com.lingo.dto;

import java.util.Map;

// Outgoing response to client
public class GuessResult {
    private final String guessName;
    private final Map<String, String> evaluation;
    private final Map<String, String> attributes;
    private final boolean isWin;

    public GuessResult(String guessName, Map<String, String> evaluation, Map<String, String> attributes, boolean isWin) {
        this.guessName = guessName;
        this.evaluation = evaluation;
        this.attributes = attributes;
        this.isWin = isWin;
    }

    public String getGuessName() {
        return guessName;
    }

    public Map<String, String> getEvaluation() {
        return evaluation;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    public boolean isWin() {
        return isWin;
    }
}
