package com.lingo.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.lingo.model.GameEntity;

@Service
public class FirestoreService implements DatabaseService {

    /**
     * Map storing game entities by their integer IDs.
     * <p>
     * This is the concrete implementation using int as the ID type.
     * Used for both ID-based lookups and daily puzzle selection.
     * </p>
     */
    private final Map<Integer, GameEntity> entityTableById = new HashMap<>();

    /**
     * The reference date used as the epoch for calculating the "Puzzle of the Day".
     * <p>
     * All daily puzzle calculations are based on the number of days elapsed since
     * this date. Using a fixed epoch ensures deterministic and consistent puzzle
     * selection across all clients.
     * </p>
     */
    private static final LocalDate EPOCH_START = LocalDate.of(1969, 6, 7);

    @Override
    public <T> GameEntity getEntityById(T id) {
        // Concrete implementation: convert to int and look up in the map
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        if (id instanceof Integer integer) {
            return entityTableById.get(integer);
        }
        throw new IllegalArgumentException("Unsupported ID type: " + id.getClass().getSimpleName() + ". Expected Integer.");
    }

    @Override
    public GameEntity getDailyTarget() {
        if (entityTableById.isEmpty()) {
            throw new IllegalStateException("Cannot get daily target because entity map is empty");
        }
        long daysSinceEpoch = ChronoUnit.DAYS.between(EPOCH_START, LocalDate.now());
        List<GameEntity> entities = new java.util.ArrayList<>(entityTableById.values());
        int index = (int) (daysSinceEpoch % entities.size());
        return entities.get(index);
    }

    @Override
    public GameEntity getDailyTargetForGameType(int gameType) {
        throw new UnsupportedOperationException("getDailyTargetForGameType is not implemented yet");
    }

}
