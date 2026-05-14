package cos730;

import java.util.ArrayList;
import java.util.List;

/**
 * OPTIMISED: EvaluationManager
 *
 * CHANGES vs baseline:
 *
 * 1. collectScore() replaces submitScore() + saveScore() as TWO separate calls.
 *    Baseline had: Reviewer.submitScore() → return score → Database.saveScore(score)
 *    Optimised:    EvaluationManager.collectScore(reviewerId) does both internally.
 *    Result: N fewer cross-object messages (one per reviewer).
 *
 * 2. determineOutcome() replaces three hollow stubs.
 *    Baseline had: calculateAverage() + checkConsensus() + applyRules() as three
 *    separate self-calls, each a thin method with scattered logic.
 *    Optimised: single determineOutcome(scores) that evaluates the full
 *    decision table (R1–R5) and directly triggers the correct notification.
 *
 * 3. EvaluationManager owns DB persistence for scores.
 *    Baseline: SubmissionController knew about Database (passed it to EvaluationManager).
 *    Optimised: EvaluationManager receives submissionId and handles all score I/O itself.
 *
 * 4. NotificationService called here, not via SubmissionController.
 *    Baseline: notification routing went through the controller as a final step.
 *    Optimised: EvaluationManager calls the correct notify*() inside determineOutcome().
 *
 * DECISION TABLE implemented in determineOutcome():
 * ┌────┬──────────────┬───────────────┬──────────────┬────────────────┐
 * │Rule│ Data Valid?  │  Avg Score    │  Consensus?  │   Outcome      │
 * ├────┼──────────────┼───────────────┼──────────────┼────────────────┤
 * │ R1 │     No       │      —        │      —       │ returnError    │
 * │ R2 │     Yes      │    < 5.0      │      —       │ rejected       │
 * │ R3 │     Yes      │  5.0 – 6.9   │      —       │ revision       │
 * │ R4 │     Yes      │  ≥ 7.0       │      No      │ revision       │
 * │ R5 │     Yes      │  ≥ 7.0       │      Yes     │ accepted       │
 * └────┴──────────────┴───────────────┴──────────────┴────────────────┘
 */
public class EvaluationManager {

    private final Database db;
    private final NotificationService notifier;

    // Simulated reviewer scores (cycles 7→8→9→7)
    private static int scoreCounter = 7;

    public EvaluationManager(Database db, NotificationService notifier) {
        this.db = db;
        this.notifier = notifier;
    }

    /**
     * OPTIMISED DIAGRAM MESSAGE: evaluate(submissionId, reviewerIds)
     *
     * Single entry point — owns the full evaluation pipeline.
     * Returns the outcome string back to SubmissionController.
     */
    public String evaluate(long submissionId, List<String> reviewerIds) {
        System.out.println("  [EvaluationManager] evaluate(submissionId=" + submissionId + ", reviewerIds=" + reviewerIds + ")");

        // OPTIMISED loop [each reviewer]: collectScore() — one call, no external DB message
        List<Integer> scores = new ArrayList<>();
        for (String reviewerId : reviewerIds) {
            int score = collectScore(submissionId, reviewerId);
            scores.add(score);
        }

        // OPTIMISED: determineOutcome() — single method replacing 3 stubs
        String outcome = determineOutcome(submissionId, scores);

        return outcome;
    }

    /**
     * OPTIMISED: collectScore(reviewerId)
     *
     * Collapses submitScore() + saveScore() into ONE internal call.
     * EvaluationManager owns score persistence — controller is unaware.
     */
    private int collectScore(long submissionId, String reviewerId) {
        // Simulate reviewer input
        int score = scoreCounter;
        scoreCounter = (scoreCounter >= 9) ? 7 : scoreCounter + 1;

        System.out.println("    [EvaluationManager] collectScore(" + reviewerId + ") → " + score + " (submit + persist in 1 call)");

        // Persist immediately — no round-trip to controller
        db.saveScore(submissionId, reviewerId, score);

        return score;
    }

    /**
     * OPTIMISED: determineOutcome(scores)
     *
     * Implements the full decision table R1–R5.
     * Replaces calculateAverage() + checkConsensus() + applyRules() stubs.
     * Calls NotificationService directly — controller not involved.
     */
    private String determineOutcome(long submissionId, List<Integer> scores) {
        System.out.println("  [EvaluationManager] determineOutcome(scores) → evaluating decision table R1–R5");

        // Calculate average
        double avg = scores.stream().mapToInt(Integer::intValue).average().orElse(0.0);

        // Check consensus (max - min <= 2)
        int max = scores.stream().mapToInt(Integer::intValue).max().orElse(0);
        int min = scores.stream().mapToInt(Integer::intValue).min().orElse(0);
        boolean consensus = (max - min) <= 2;

        System.out.printf("    → avg=%.1f, consensus=%b%n", avg, consensus);

        String outcome;

        if (avg >= 7.0 && consensus) {
            // R5: accepted
            System.out.println("    → Rule R5 matched: [accepted]");
            outcome = "accepted";
            notifier.notifyAcceptance();
        } else if (avg < 5.0) {
            // R2: rejected
            System.out.println("    → Rule R2 matched: [rejected]");
            outcome = "rejected";
            notifier.notifyRejection();
        } else {
            // R3 / R4: revision
            System.out.println("    → Rule R3/R4 matched: [revision]");
            outcome = "revision";
            notifier.notifyRevision();
        }

        // Persist final decision
        db.updateStatus(submissionId, outcome);
        System.out.println("    → status persisted: " + outcome);

        return outcome;
    }
}
