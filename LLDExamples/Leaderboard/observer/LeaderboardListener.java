package LLDExamples.Leaderboard.observer;

import LLDExamples.Leaderboard.model.ScoreEntry;

/**
 * Observer: anyone who wants to react to leaderboard changes
 * (live UI, push notifications, achievements) without the leaderboard knowing about them.
 *
 * Callbacks run OUTSIDE the leaderboard's lock, so a slow listener never blocks score updates.
 */
public interface LeaderboardListener {
    void onScoreUpdated(String boardId, ScoreEntry entry);

    void onNewLeader(String boardId, ScoreEntry leader);
}
