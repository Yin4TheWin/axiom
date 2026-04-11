package com.lingo.service;

import com.lingo.model.GameEntity;

/**
 * Service interface for managing database operations related to game entities.
 * <p>
 * This interface defines the contract for retrieving game entities and for accessing
 * the "Puzzle of the Day" target based on the current date and game type.
 * </p>
 * 
 * @author Franklin Yin
 * @version 1.0
 * @see GameEntity
 */
public interface DatabaseService {

    /**
     * Retrieves a game entity by its unique identifier.
     * <p>
     * The ID type is generic, allowing implementations to support different identifier types.
     * </p>
     * 
     * @param <T> the type of the identifier
     * @param id the unique identifier of the entity to retrieve
     * @return the {@code GameEntity} with the specified ID, or {@code null} if not found
     */
    <T> GameEntity getEntityById(T id);

    /**
     * Retrieves the "Puzzle of the Day" target based on the current date.
     * <p>
     * All users receive the same puzzle target for a given day,
     * ensuring a consistent experience across all clients.
     * </p>
     * 
     * @return the {@code GameEntity} representing today's puzzle target
     */
    GameEntity getDailyTarget();

    /**
     * Retrieves the "Puzzle of the Day" target for a specific game type.
     * <p>
     * All users receive the same puzzle target for a given day and game type,
     * ensuring a consistent experience across all clients.
     * </p>
     * 
     * @param gameType the type of game for which to retrieve the daily target
     * @return the {@code GameEntity} representing today's puzzle target for the specified game type
     * @throws IllegalArgumentException if gameType is not supported
     * @see GameEntity
     */
    GameEntity getDailyTargetForGameType(int gameType);
}
