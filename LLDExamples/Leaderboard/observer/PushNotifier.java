package LLDExamples.Leaderboard.observer;

import LLDExamples.Leaderboard.model.ScoreEntry;

/**
 * Stand-in for a mobile push service (FCM / APNs).
 * Only cares about someone taking #1; every-score pushes would spam users.
 *
 * Adding this class needed ZERO changes to Leaderboard: that's the point of Observer.
 * One instance can be subscribed to many boards (shared -> aggregation, not composition).
 */
public class PushNotifier implements LeaderboardListener {
    @Override
    public void onScoreUpdated(String boardId, ScoreEntry entry) {
        // not interested: pushing on every score change would spam users
    }

    @Override
    public void onNewLeader(String boardId, ScoreEntry leader) {
        System.out.println("  [PUSH -> all " + boardId + " players] " + leader.getPlayerId()
                + " is now #1 with " + leader.getScore() + "!");
    }
}
