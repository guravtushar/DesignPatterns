package LLDExamples.Leaderboard.observer;

import LLDExamples.Leaderboard.model.ScoreEntry;

/** Stand-in for a real UI or notification service: prints events. */
public class ConsoleNotifier implements LeaderboardListener {
    @Override
    public void onScoreUpdated(String boardId, ScoreEntry entry) {
        System.out.println("  [" + boardId + "] score updated: " + entry);
    }

    @Override
    public void onNewLeader(String boardId, ScoreEntry leader) {
        System.out.println("  [" + boardId + "] NEW LEADER: " + leader);
    }
}
