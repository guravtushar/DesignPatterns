package LLDExamples.Leaderboard.strategy;

/**
 * Strategy: how a newly submitted score combines with the player's current score.
 * This is the real difference between leaderboards (total points vs best attempt).
 */
public interface ScoringStrategy {
    /** @param current the player's score so far (0 for a new player) */
    long newScore(long current, long submitted);
}
