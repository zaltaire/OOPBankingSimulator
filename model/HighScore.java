package model;

import exceptions.InvalidSaveDataException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Objects;

/**
 * Immutable high-score record implementing {@link Comparable} for descending
 * score order, with CSV serialization and validation.
 */
public class HighScore implements Comparable<HighScore> {

    private final String playerName;
    private final double score;
    private final int quartersPlayed;
    private final LocalDate date;

    /**
     * Constructs a {@code HighScore} entry.
     *
     * @param playerName     the player's name
     * @param score          the final score achieved
     * @param quartersPlayed total quarters played
     * @param date           the date the score was recorded
     */
    public HighScore(String playerName, double score, int quartersPlayed, LocalDate date) {
        this.playerName = playerName == null ? "Anonymous" : playerName.trim();
        this.score = score;
        this.quartersPlayed = quartersPlayed;
        this.date = date == null ? LocalDate.now() : date;
    }

    /** @return the player's name */
    public String getPlayerName() {
        return playerName;
    }

    /** @return the final score */
    public double getScore() {
        return score;
    }

    /** @return total quarters played */
    public int getQuartersPlayed() {
        return quartersPlayed;
    }

    /** @return the date recorded */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Compares high scores in descending order by score.
     *
     * @param other the other {@code HighScore} to compare against
     * @return negative if this score is higher, positive if lower, 0 if equal
     */
    @Override
    public int compareTo(HighScore other) {
        return Double.compare(other.score, this.score);
    }

    /**
     * Serializes this high score as a single CSV line:
     * {@code name,score,quarters,date}, replacing any commas in the name.
     *
     * @return CSV representation of this high score
     */
    public String toCsv() {
        String safeName = playerName.replace(",", ";");
        return String.format(Locale.US, "%s,%.2f,%d,%s",
                safeName, score, quartersPlayed, date.toString());
    }

    /**
     * Parses a CSV line into a {@link HighScore}.
     *
     * @param line the CSV line ({@code name,score,quarters,date})
     * @return the parsed {@code HighScore}
     * @throws InvalidSaveDataException if the line is malformed or unparseable
     */
    public static HighScore fromCsv(String line) throws InvalidSaveDataException {
        if (line == null || line.isBlank()) {
            throw new InvalidSaveDataException("High score line is empty.");
        }
        String[] parts = line.split(",", -1);
        if (parts.length != 4) {
            throw new InvalidSaveDataException("Expected 4 CSV fields, found " + parts.length + ": " + line);
        }
        try {
            String name = parts[0].trim();
            double parsedScore = Double.parseDouble(parts[1].trim());
            int parsedQuarters = Integer.parseInt(parts[2].trim());
            LocalDate parsedDate = LocalDate.parse(parts[3].trim());
            return new HighScore(name, parsedScore, parsedQuarters, parsedDate);
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new InvalidSaveDataException("Failed to parse high score line: " + line, e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof HighScore)) {
            return false;
        }
        HighScore other = (HighScore) o;
        return Double.compare(other.score, score) == 0
                && Objects.equals(playerName, other.playerName)
                && Objects.equals(date, other.date);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return Objects.hash(playerName, score, date);
    }
}
