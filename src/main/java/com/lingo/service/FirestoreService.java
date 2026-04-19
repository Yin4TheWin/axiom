package com.lingo.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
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
        try {
            int index = getDateIndex();
            DocumentSnapshot document = firestore.collection("daily_targets").document(String.valueOf(index)).get().get();
            
            if (document.exists()) {
                // The daily_targets collection just holds a pointer to the real entity ID
                String targetId = document.getString("targetId");
                return getEntityById(targetId);
            } else {
                throw new IllegalStateException("No daily puzzle has been configured for index: " + index);
            }
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Error fetching daily target from Firestore", e);
        }
    }

    private int getDateIndex() throws ExecutionException, InterruptedException {
        LocalDate date = LocalDate.now();
        LocalDate epoch = LocalDate.of(2020, 1, 1);
        long daysSinceEpoch = ChronoUnit.DAYS.between(epoch, date);
        
        // Fetch collection size dynamically
        int collectionSize = (int) firestore.collection("entities")
            .limit(1)
            .get()
            .get()
            .size();
        
        return (int) (daysSinceEpoch % (collectionSize > 0 ? collectionSize : 1));
    }
}