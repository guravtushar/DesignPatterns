package LLDExamples.Leaderboard.model;

import java.util.Comparator;

/**
 * One player's position on a leaderboard.
 *
 * IMMUTABLE on purpose: it lives inside a TreeSet, and changing the score of an
 * element already in a TreeSet silently breaks the set's ordering.
 * To change a score we remove the old entry and insert a new one.
 */
public class ScoreEntry {
    private final String playerId;
    private final long score;
    private final long sequence;   // order in which this score was reached (tie-breaker)

    /** Higher score first; on a tie, whoever reached the score first ranks higher. */
    public static final Comparator<ScoreEntry> RANK_ORDER =
            Comparator.comparingLong(ScoreEntry::getScore).reversed()
                      .thenComparingLong(ScoreEntry::getSequence);

    public ScoreEntry(String playerId, long score, long sequence) {
        this.playerId = playerId;
        this.score = score;
        this.sequence = sequence;
    }

    public String getPlayerId() { return playerId; }
    public long getScore() { return score; }
    public long getSequence() { return sequence; }

    @Override
    public String toString() { return playerId + "=" + score; }
}
