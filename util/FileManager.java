package util;

import exceptions.InvalidSaveDataException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.EOFException;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.StreamCorruptedException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import model.GameState;
import model.HighScore;

/**
 * Central persistence manager for saving/loading {@link GameState} files,
 * auto-saves, and the {@code data/highscores.csv} leaderboard.
 *
 * // Pattern: Singleton
 * Exactly one instance is needed to coordinate all disk I/O against the
 * shared {@code data/} directory and prevent conflicting writes.
 */
public final class FileManager {

    private static final Logger LOGGER = Logger.getLogger(FileManager.class.getName());
    private static final Path DATA_DIR = Paths.get("data");
    private static final Path AUTOSAVE_PATH = DATA_DIR.resolve("autosave.dat");
    private static final Path HIGHSCORES_PATH = DATA_DIR.resolve("highscores.csv");
    private static final int MAX_HIGH_SCORES = 10;

    private static FileManager instance;

    private FileManager() {
        // Private constructor for Singleton.
    }

    /**
     * Returns the single {@code FileManager} instance.
     *
     * @return the singleton {@code FileManager}
     */
    public static synchronized FileManager getInstance() {
        if (instance == null) {
            instance = new FileManager();
        }
        return instance;
    }

    private void ensureDataDir() throws IOException {
        Files.createDirectories(DATA_DIR);
    }

    /**
     * Serializes {@code state} to the given {@link Path}.
     *
     * @param s the game state to save
     * @param p the destination file path
     * @throws IOException if an I/O error occurs
     */
    public void saveGame(GameState s, Path p) throws IOException {
        Path parent = p.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(p))) {
            oos.writeObject(s);
        }
    }

    /**
     * Deserializes a {@link GameState} from the given {@link Path}.
     *
     * @param p the source file path
     * @return the loaded {@link GameState}
     * @throws IOException              if an I/O error occurs
     * @throws InvalidSaveDataException if the file is empty or corrupted
     */
    public GameState loadGame(Path p) throws IOException, InvalidSaveDataException {
        if (!Files.exists(p) || Files.size(p) == 0L) {
            throw new InvalidSaveDataException("Save file is missing or empty: " + p);
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(p))) {
            Object obj = ois.readObject();
            if (!(obj instanceof GameState)) {
                throw new InvalidSaveDataException("Unexpected object type in save file: " + p);
            }
            return (GameState) obj;
        } catch (ClassNotFoundException | InvalidClassException | EOFException | StreamCorruptedException e) {
            throw new InvalidSaveDataException("Corrupted or incompatible save file: " + p, e);
        }
    }

    /**
     * Automatically saves {@code s} to {@code data/autosave.dat}, logging any
     * failure rather than swallowing it silently.
     *
     * @param s the game state to auto-save
     */
    public void autoSave(GameState s) {
        try {
            ensureDataDir();
            saveGame(s, AUTOSAVE_PATH);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to write auto-save file", e);
        }
    }

    /**
     * Attempts to load {@code data/autosave.dat}, returning
     * {@link Optional#empty()} if the file is missing or corrupted.
     *
     * @return an {@link Optional} containing the auto-saved {@link GameState}, or empty
     */
    public Optional<GameState> loadAutoSave() {
        if (!Files.exists(AUTOSAVE_PATH)) {
            return Optional.empty();
        }
        try {
            return Optional.of(loadGame(AUTOSAVE_PATH));
        } catch (IOException | InvalidSaveDataException e) {
            LOGGER.log(Level.WARNING, "Auto-save could not be loaded; ignoring", e);
            return Optional.empty();
        }
    }

    /**
     * Loads and returns all valid high scores from {@code data/highscores.csv}
     * sorted in descending order by score.
     *
     * @return sorted list of {@link HighScore} entries (empty if file is missing)
     */
    public List<HighScore> loadHighScores() {
        if (!Files.exists(HIGHSCORES_PATH)) {
            return new ArrayList<>();
        }
        List<HighScore> scores = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(HIGHSCORES_PATH, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                try {
                    scores.add(HighScore.fromCsv(line));
                } catch (InvalidSaveDataException e) {
                    LOGGER.log(Level.WARNING, "Skipping corrupted high score line: " + line, e);
                }
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to read high scores file", e);
        }
        return scores.stream()
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toList());
    }

    /**
     * Adds a new {@link HighScore} to {@code data/highscores.csv}, retaining
     * only the top 10 scores in descending order.
     *
     * @param h the new high score to record
     * @throws IOException if writing the leaderboard file fails
     */
    public void addHighScore(HighScore h) throws IOException {
        ensureDataDir();
        List<HighScore> scores = new ArrayList<>(loadHighScores());
        scores.add(h);
        List<HighScore> topTen = scores.stream()
                .sorted(Comparator.naturalOrder())
                .limit(MAX_HIGH_SCORES)
                .collect(Collectors.toList());

        try (BufferedWriter writer = Files.newBufferedWriter(HIGHSCORES_PATH, StandardCharsets.UTF_8)) {
            for (HighScore entry : topTen) {
                writer.write(entry.toCsv());
                writer.newLine();
            }
        }
    }
}
