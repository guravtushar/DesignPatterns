package LLDExamples.Leaderboard.service;

import LLDExamples.Leaderboard.exception.LeaderboardException;
import LLDExamples.Leaderboard.strategy.ScoringStrategy;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Creates leaderboards and keeps them in a registry (a simple factory).
 * Not a Singleton: it's created once in Main and passed around, which keeps it testable.
 *
 * Operations:
 *   1. createLeaderboard(id, strategy)
 *   2. getLeaderboard(id)
 *   3. removeLeaderboard(id)
 *
 * Each Leaderboard has its own lock, so traffic on one game never blocks another.
 */
public class LeaderboardManager {
    private final Map<String, Leaderboard> boards = new ConcurrentHashMap<>();

    // 1. putIfAbsent is atomic: two threads creating the same id -> exactly one wins.
    public Leaderboard createLeaderboard(String id, ScoringStrategy strategy) {
        Leaderboard board = new Leaderboard(id, strategy);
        if (boards.putIfAbsent(id, board) != null) {
            throw new LeaderboardException("Leaderboard already exists: " + id);
        }
        return board;
    }

    // 2.
    public Leaderboard getLeaderboard(String id) {
        Leaderboard board = boards.get(id);
        if (board == null) {
            throw new LeaderboardException("No leaderboard: " + id);
        }
        return board;
    }

    // 3.
    public void removeLeaderboard(String id) { boards.remove(id); }
}
