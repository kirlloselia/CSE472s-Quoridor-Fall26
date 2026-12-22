package com.quoridor.persistence;

import com.google.gson.JsonParseException;
import com.quoridor.model.GameState;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Bonus Save/Load Manager reading and writing Quoridor save files on disk.
 * @author George
 */
public class SaveLoadManager {

    private final GameSerializer serializer;

    public SaveLoadManager() {
        this(new GameSerializer());
    }

    public SaveLoadManager(GameSerializer serializer) {
        this.serializer = Objects.requireNonNull(serializer);
    }

    /**
     * Saves {@code state} as JSON to {@code filePath}.
     */
    public void save(GameState state, Path filePath) throws IOException {
        Objects.requireNonNull(state, "state must not be null");
        Objects.requireNonNull(filePath, "filePath must not be null");
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        String json = serializer.toJson(state);
        Files.writeString(filePath, json, StandardCharsets.UTF_8);
    }

    /**
     * Loads a {@link GameState} from {@code filePath}.
     */
    public GameState load(Path filePath) throws IOException {
        Objects.requireNonNull(filePath, "filePath must not be null");
        String json = Files.readString(filePath, StandardCharsets.UTF_8);
        try {
            return serializer.fromJson(json);
        } catch (JsonParseException | IllegalArgumentException e) {
            throw new IOException("Invalid or corrupted save file: " + e.getMessage(), e);
        }
    }
}
