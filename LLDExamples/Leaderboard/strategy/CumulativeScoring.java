package LLDExamples.Leaderboard.strategy;

/** Points add up over time (e.g. a quiz league, XP). */
public class CumulativeScoring implements ScoringStrategy {
    @Override
    public long newScore(long current, long submitted) { return current + submitted; }
}
