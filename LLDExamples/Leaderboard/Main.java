package LLDExamples.Leaderboard;

import LLDExamples.Leaderboard.exception.LeaderboardException;
import LLDExamples.Leaderboard.observer.ConsoleNotifier;
import LLDExamples.Leaderboard.observer.PushNotifier;
import LLDExamples.Leaderboard.service.Leaderboard;
import LLDExamples.Leaderboard.service.LeaderboardManager;
import LLDExamples.Leaderboard.strategy.CumulativeScoring;
import LLDExamples.Leaderboard.strategy.MaxScoring;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) throws Exception {
        LeaderboardManager manager = new LeaderboardManager();
        PushNotifier push = new PushNotifier();   // one instance, shared by two boards below

        // 1. Max-score board with two observers
        System.out.println("== 1. Arcade (MaxScoring) ==");
        Leaderboard arcade = manager.createLeaderboard("arcade", new MaxScoring());
        arcade.subscribe(new ConsoleNotifier());
        arcade.subscribe(push);
        arcade.submitScore("alice", 100);
        arcade.submitScore("bob", 100);     // tie: alice got there first, so she stays ahead
        arcade.submitScore("carol", 250);   // new leader
        arcade.submitScore("alice", 50);    // lower than her best -> ignored, no event
        System.out.println("Top 3: " + arcade.getTopK(3));
        System.out.println("Rank of bob: " + arcade.getRank("bob"));

        // 2. Cumulative board
        System.out.println("\n== 2. Quiz (CumulativeScoring) ==");
        Leaderboard quiz = manager.createLeaderboard("quiz", new CumulativeScoring());
        quiz.subscribe(push);               // same PushNotifier as arcade: listeners can be shared
        quiz.submitScore("alice", 30);
        quiz.submitScore("bob", 50);
        quiz.submitScore("alice", 40);      // 30 + 40 = 70, overtakes bob
        System.out.println("Top 10 (only 2 players): " + quiz.getTopK(10));

        // 3. Edge cases
        System.out.println("\n== 3. Edge cases ==");
        expectError(() -> arcade.getRank("ghost"));
        expectError(() -> arcade.submitScore("dave", -5));
        expectError(() -> arcade.getTopK(0));
        expectError(() -> manager.createLeaderboard("arcade", new MaxScoring()));
        arcade.removePlayer("carol");
        System.out.println("After removing carol: " + arcade.getTopK(3));

        // 4. Concurrency: same player, many threads -> no lost updates
        System.out.println("\n== 4. Concurrency: 1000 threads add +1 to the same player ==");
        Leaderboard race = manager.createLeaderboard("race", new CumulativeScoring());
        runConcurrently(1000, i -> race.submitScore("p1", 1));
        System.out.println("Expected 1000, got " + race.getScore("p1"));

        // 5. Concurrency: writers and readers at the same time -> map and set stay consistent
        System.out.println("\n== 5. Concurrency: 50 players x 100 updates, with readers running ==");
        Leaderboard busy = manager.createLeaderboard("busy", new CumulativeScoring());
        AtomicInteger readerErrors = new AtomicInteger();
        runConcurrently(5000, i -> {
            String player = "p" + (i % 50);
            busy.submitScore(player, 1);
            try {
                busy.getTopK(5);
                busy.getRank(player);       // would throw if a reader saw the player "missing"
            } catch (RuntimeException e) {
                readerErrors.incrementAndGet();
            }
        });
        long total = busy.getTopK(1000).stream().mapToLong(e -> e.getScore()).sum();
        System.out.println("Players: " + busy.getTopK(1000).size() + " (expected 50)");
        System.out.println("Total score: " + total + " (expected 5000)");
        System.out.println("Reader errors: " + readerErrors.get() + " (expected 0)");
    }

    // ---------------- HELPERS ----------------

    private static void runConcurrently(int tasks, java.util.function.IntConsumer task) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(16);
        for (int i = 0; i < tasks; i++) {
            final int n = i;
            pool.submit(() -> task.accept(n));
        }
        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);
    }

    private static void expectError(Runnable action) {
        try {
            action.run();
            System.out.println("  (no error?)");
        } catch (LeaderboardException e) {
            System.out.println("  rejected: " + e.getMessage());
        }
    }
}
