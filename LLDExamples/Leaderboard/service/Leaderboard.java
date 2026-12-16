package LLDExamples.Leaderboard.service;

import LLDExamples.Leaderboard.exception.LeaderboardException;
import LLDExamples.Leaderboard.model.ScoreEntry;
import LLDExamples.Leaderboard.observer.LeaderboardListener;
import LLDExamples.Leaderboard.strategy.ScoringStrategy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * One leaderboard (e.g. one per game or contest).
 *
 * Operations:
 *   1. submitScore(playerId, score)   O(log n)
 *   2. getTopK(k)                     O(k)
 *   3. getRank(playerId)              O(n)  (O(log n) needs an order-statistic tree / Redis ZSET)
 *   4. getScore(playerId)             O(1)
 *   5. removePlayer(playerId)         O(log n)
 *   6. reset()
 *   7. subscribe(listener)
 *
 * Two structures that must always agree:
 *   scores  : playerId -> entry, for O(1) lookup of a player's current entry
 *   ranking : entries sorted by rank, for top-K and rank queries
 *
 * Thread safety: every read and write of scores/ranking happens inside synchronized(lock).
 * An update touches BOTH structures (remove old, insert new, put in map); without one lock
 * around all of it, two threads can lose an update or a reader can see the player missing.
 */
public class Leaderboard {
    private final String id;
    private final ScoringStrategy strategy;

    private final Map<String, ScoreEntry> scores = new HashMap<>();
    private final TreeSet<ScoreEntry> ranking = new TreeSet<>(ScoreEntry.RANK_ORDER);
    private long sequence = 0;                       // guarded by lock; gives each update a unique tie-break order
    private final Object lock = new Object();        // private lock: outside code can't synchronize on it

    // Copy-on-write: subscribe() needs no lock, and iterating it outside the lock is safe
    private final List<LeaderboardListener> listeners = new CopyOnWriteArrayList<>();

    public Leaderboard(String id, ScoringStrategy strategy) {
        this.id = id;
        this.strategy = strategy;
    }

    // 1. Submit a score; the strategy decides how it combines with the current score.
    public void submitScore(String playerId, long score) {
        validate(playerId, score);
        ScoreEntry updated;
        boolean leaderChanged;

        synchronized (lock) {
            ScoreEntry old = scores.get(playerId);
            long current = (old == null) ? 0 : old.getScore();
            long next = strategy.newScore(current, score);
            if (old != null && next == current) {
                return;                              // nothing changed, e.g. a lower score under MaxScoring
            }

            String previousLeader = ranking.isEmpty() ? null : ranking.first().getPlayerId();

            if (old != null) {
                ranking.remove(old);                 // remove BEFORE creating the new entry (entries are immutable)
            }
            updated = new ScoreEntry(playerId, next, ++sequence);
            ranking.add(updated);
            scores.put(playerId, updated);

            leaderChanged = ranking.first() == updated && !playerId.equals(previousLeader);
        }

        // Notify outside the lock: slow listeners must not block other writers or readers
        for (LeaderboardListener l : listeners) {
            l.onScoreUpdated(id, updated);
            if (leaderChanged) {
                l.onNewLeader(id, updated);
            }
        }
    }

    // 2. Top K players, best first. Returns a copy (a snapshot), never the live set.
    public List<ScoreEntry> getTopK(int k) {
        if (k <= 0) {
            throw new LeaderboardException("k must be positive, got " + k);
        }
        synchronized (lock) {
            List<ScoreEntry> top = new ArrayList<>(Math.min(k, ranking.size()));
            for (ScoreEntry e : ranking) {
                if (top.size() == k) break;
                top.add(e);
            }
            return top;                              // k > number of players -> everyone
        }
    }

    // 3. 1-based rank. Ties are broken by who reached the score first, so ranks are unique.
    public int getRank(String playerId) {
        synchronized (lock) {
            ScoreEntry entry = getEntryOrThrow(playerId);
            return ranking.headSet(entry).size() + 1;   // number of players strictly ahead + 1
        }
    }

    // 4. Current score of a player.
    public long getScore(String playerId) {
        synchronized (lock) {
            return getEntryOrThrow(playerId).getScore();
        }
    }

    // 5. Remove a player (ban, cheating, account deleted).
    public void removePlayer(String playerId) {
        synchronized (lock) {
            ranking.remove(getEntryOrThrow(playerId));
            scores.remove(playerId);
        }
    }

    // 6. Clear the board (e.g. a new season).
    public void reset() {
        synchronized (lock) {
            scores.clear();
            ranking.clear();
        }
    }

    // 7. Register an observer.
    public void subscribe(LeaderboardListener listener) { listeners.add(listener); }

    public String getId() { return id; }

    // ---------------- HELPERS ----------------

    private void validate(String playerId, long score) {
        if (playerId == null || playerId.trim().isEmpty()) {
            throw new LeaderboardException("playerId is required");
        }
        if (score < 0) {
            throw new LeaderboardException("score cannot be negative: " + score);
        }
    }

    /** Caller must hold the lock. */
    private ScoreEntry getEntryOrThrow(String playerId) {
        ScoreEntry entry = scores.get(playerId);
        if (entry == null) {
            throw new LeaderboardException("Unknown player " + playerId + " on board " + id);
        }
        return entry;
    }
}
