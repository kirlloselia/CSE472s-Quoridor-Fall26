package com.quoridor.persistence;

import com.quoridor.model.GameState;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Bonus Save/Load Manager reading and writing Quoridor save files on disk (Section 5).
 * <p>
 * Assigned to: <b>Mark</b>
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
        // TODO(Mark): Create parent directory if needed, serialize state, and write UTF-8 text to filePath.
        throw new UnsupportedOperationException("TODO(Mark): Implement SaveLoadManager.save");
    }

    /**
     * Loads a {@link GameState} from {@code filePath}.
     */
    public GameState load(Path filePath) throws IOException {
        // TODO(Mark): Read UTF-8 text from filePath, deserialize via serializer.fromJson(...),
        //  and wrap JsonSyntaxException / validation errors cleanly in IOException.
        throw new UnsupportedOperationException("TODO(Mark): Implement SaveLoadManager.load");
    }
}
