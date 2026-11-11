package com.ufund.api.ufundapi.repository;

import java.util.Optional;
import java.util.function.Predicate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import com.ufund.api.ufundapi.entity.Session;

// Stores login sessions in data/sessions.json
// TLDR: This repository manages login sessions, allowing to find, save, and delete sessions based on their token hash.
// **Also all methods are synchronized to prevent concurrent modifications and a race conditions.
@Repository 
public class SessionFileRepository extends JsonListFile<Session> {

    /**
     * Constructs a session file repository.
     * @param filename the file used to store sessions
     * @param objectMapper the object mapper used to serialize and deserialize sessions
     */
    public SessionFileRepository(@Value("${sessions.file}") String filename, ObjectMapper objectMapper) {
        super(filename, objectMapper, Session.class);
    }

    /**
     * Finds a session by its token hash.
     * @param tokenHash the token hash of the session to find
     * @return an optional containing the session if found, otherwise empty
     */
    public synchronized Optional<Session> findByTokenHash(String tokenHash){
        return items.stream()
                .filter(s -> s.tokenHash().equals(tokenHash))
                .findFirst();
    }

    /**
     * Saves a session, replacing any existing session with the same token hash.
     * @param session the session to save
     */
    public synchronized void save(Session session) {
        items.removeIf(s -> s.tokenHash().equals(session.tokenHash()));
        items.add(session);
        writeToFile();
    }

    /**
     * Deletes a session by its token hash.
     * @param tokenHash the token hash of the session to delete
     */
    public synchronized void deleteByTokenHash(String tokenHash) {
        if (items.removeIf(s -> s.tokenHash().equals(tokenHash))) {
            writeToFile();
        }
    }

    /**
     * Deletes all sessions matching the given user ID.
     * @param userId the user ID whose sessions should be deleted
     */
    public synchronized void deleteByUserId(long userId){
        if (items.removeIf(s -> s.userId() == userId)) {
            writeToFile();
        }
    }

    /**
     * Deletes sessions matching the predicate.
     * (Will mostly be used to delete expired sessions.)
     * @param predicate condition used to determine which sessions to delete
     */
    public synchronized void deleteIf(Predicate<Session> predicate) {
        if (items.removeIf(predicate)) {
            writeToFile();
        }
    }
}
