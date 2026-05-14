package cos730;

import java.util.List;

/**
 * LIFELINE: EvaluationManager
 *
 * Diagram messages:
 *   - startEvaluation()          → entry point from SubmissionController
 *   loop [each reviewer]:
 *     - submitScore()            → Reviewer
 *     - saveScore(score)         → Database
 *   - calculateAverage()         → self-call
 *   - checkConsensus()           → self-call
 *   - applyRules()               → self-call → triggers alt block
 *   alt [accepted]  → notifyAcceptance()
 *   alt [rejected]  → notifyRejection()
 *   alt [revision]  → notifyRevision()
 *
 * NOTE (Task 2 flag): EvaluationManager owns scoring, averaging, consensus
 * AND notification triggering — low cohesion, should be split.
 * Also calls back into Database directly — tight coupling.
 */
public class EvaluationManager {

    private final Database db;
    private final NotificationService notifier;

    // State accumulated during evaluation
    private double averageScore;
    private boolean consensusReached;

    public EvaluationManager(Database db, NotificationService notifier) {
        this.db = db;
        this.notifier = notifier;
    }

    // -----------------------------------------------------------------------
    // DIAGRAM MESSAGE: startEvaluation()  [SubmissionController → EvaluationManager]
    // No parameters — reviewer list is fetched internally from DB, matching diagram.
    // -----------------------------------------------------------------------
    public void startEvaluation() {
        System.out.println("  [EvaluationManager] startEvaluation()");

        // Load reviewer names from DB so we know who to loop over
        List<String> reviewerNames = db.fetchReviewers();

        // --- DIAGRAM: loop [each reviewer] ---
        for (String name : reviewerNames) {
            Reviewer r = new Reviewer(name);

            // DIAGRAM MESSAGE: submitScore(score)  [EvaluationManager → Reviewer]
            // Reviewer generates/holds the score; returns it so EvaluationManager
            // can immediately pass it to saveScore(score).
            int score = r.submitScore();

            // DIAGRAM MESSAGE: saveScore(score) → Database
            db.saveScore(name, score);
        }

        // DIAGRAM MESSAGE: calculateAverage() — self-call, no parameters
        calculateAverage();

        // DIAGRAM MESSAGE: checkConsensus() — self-call, no parameters
        checkConsensus();

        // DIAGRAM MESSAGE: applyRules() — self-call → triggers alt
        applyRules();
    }

    // -----------------------------------------------------------------------
    // DIAGRAM MESSAGE: calculateAverage()  — self-call, no parameters
    // Reads scores from DB internally.
    // -----------------------------------------------------------------------
    private void calculateAverage() {
        System.out.println("  [EvaluationManager] calculateAverage()");
        List<Integer> scores = db.getRawDb().getScores(db.getCurrentSubmissionId());
        if (scores.isEmpty()) { averageScore = 0; return; }
        int sum = scores.stream().mapToInt(Integer::intValue).sum();
        averageScore = (double) sum / scores.size();
        System.out.println("            → averageScore = " + averageScore);
    }

    // -----------------------------------------------------------------------
    // DIAGRAM MESSAGE: checkConsensus()  — self-call, no parameters
    // Reads scores from DB internally.
    // -----------------------------------------------------------------------
    private void checkConsensus() {
        System.out.println("  [EvaluationManager] checkConsensus()");
        List<Integer> scores = db.getRawDb().getScores(db.getCurrentSubmissionId());
        if (scores.size() < 2) { consensusReached = true; return; }
        int max = scores.stream().mapToInt(Integer::intValue).max().orElse(0);
        int min = scores.stream().mapToInt(Integer::intValue).min().orElse(0);
        consensusReached = (max - min) <= 2;
        System.out.println("            → consensusReached = " + consensusReached);
    }

    // -----------------------------------------------------------------------
    // DIAGRAM MESSAGE: applyRules()
    // Implements the alt [accepted / rejected / revision] block
    // -----------------------------------------------------------------------
    private void applyRules() {
        System.out.println("  [EvaluationManager] applyRules()");
        String decision;

        if (averageScore >= 7.0 && consensusReached) {
            // --- DIAGRAM: alt [accepted] ---
            decision = "accepted";
            notifier.notifyAcceptance();
        } else if (averageScore < 5.0) {
            // --- DIAGRAM: alt [rejected] ---
            decision = "rejected";
            notifier.notifyRejection();
        } else {
            // --- DIAGRAM: alt [revision] ---
            decision = "revision";
            notifier.notifyRevision();
        }

        // Persist the final decision
        db.updateStatus(decision);
        System.out.println("            → final decision: " + decision);
    }
}
