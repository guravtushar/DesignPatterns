package LLDExamples.Leaderboard.strategy;

/** Only the best attempt counts (e.g. arcade high score, fastest lap converted to points). */
public class MaxScoring implements ScoringStrategy {
    @Override
    public long newScore(long current, long submitted) { return Math.max(current, submitted); }
}
