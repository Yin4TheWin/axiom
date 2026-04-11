package com.lingo.service;

import java.time.LocalDate;
import java.util.concurrent.ExecutionException;

import org.springframework.stereotype.Service;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.lingo.model.GameEntity;

@Service
public class FirestoreService implements DatabaseService {

    private final Firestore firestore;

    public FirestoreService(Firestore firestore) {
        this.firestore = firestore;
    }

    private static String getTodayString() {
        return LocalDate.now().toString();
    }

    @Override
    public <T> GameEntity getEntityById(T id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }

        try {
            // Firestore document IDs are always Strings
            String documentId = String.valueOf(id);
            if (documentId == null || documentId.isEmpty()) {
                throw new IllegalArgumentException("Document ID cannot be null or empty");
            }
            
            // Async call to Firebase (.get().get() blocks until the data returns)
            DocumentSnapshot document = firestore.collection("entities").document(documentId).get().get();
            
            if (document.exists()) {
                return document.toObject(GameEntity.class);
            }
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Error fetching entity from Firestore", e);
        }
        return null;
    }

    @Override
    public GameEntity getDailyTarget() {
        // Use today's date as the document ID (e.g., "2026-04-10")
        String today = getTodayString();
        
        try {
            DocumentSnapshot document = firestore.collection("daily_targets").document(today).get().get();
            
            if (document.exists()) {
                // The daily_targets collection just holds a pointer to the real entity ID
                String targetId = document.getString("targetId");
                return getEntityById(targetId);
            } else {
                throw new IllegalStateException("No daily puzzle has been configured for today: " + today);
            }
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Error fetching daily target from Firestore", e);
        }
    }

    @Override
    public GameEntity getDailyTargetForGameType(int gameType) {
        String today = getTodayString();
        try {
            DocumentSnapshot document = firestore.collection("daily_targets_type_" + gameType).document(today).get().get();
            
            if (document.exists()) {
                return getEntityById(document.getString("targetId"));
            } else {
                throw new IllegalStateException("No puzzle configured for game type " + gameType + " on " + today);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error fetching typed daily target", e);
        }
    }
}