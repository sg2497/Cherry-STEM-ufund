package com.ufund.api.ufundapi.repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import tools.jackson.databind.ObjectMapper;

/**
 * Represents a JSON file containing a list of items. 
 * Will be used to keep records of tokens and sessions.
 *
 * @param <T> type of items in the list
 */
public abstract class JsonListFile<T> {

    // Path to the JSON file.
    private final Path path;

    // Object mapper used to read and write JSON.
    private final ObjectMapper objectMapper;

    // List of items stored in the JSON file.
    protected final List<T> items;

    protected JsonListFile(String filepath, ObjectMapper objectMapper, Class<T> itemClass) {
        // Get path to the JSON file and object mapper.
        this.path = Path.of(filepath);
        this.objectMapper = objectMapper;

        // Load items from the JSON file if it exists. 
        if (Files.exists(path)){
            List<T> loadedItems = objectMapper.readerForListOf(itemClass).readValue(path);
            this.items = new ArrayList<>(loadedItems);
        } else {
            // Otherwise the list is empty if the json file doesn't exist.
            this.items = new ArrayList<>();
        }
    }

    // Writes the current list of items to the JSON file.
    protected void writeToFile(){
        objectMapper.writeValue(path, items);
    }
}
