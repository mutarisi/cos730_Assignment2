package cos730;

import java.util.List;

/**
 * OPTIMISED: SubmissionController
 *
 * CHANGES vs baseline — this is the most significant optimisation:
 *
 * Baseline dependencies: UI, Validator, Database, ReviewerManager,
 *                        Reviewer (instantiated here!), EvaluationManager,
 *                        NotificationService (implicit via EvaluationManager)
 *
 * Optimised dependencies: UI, Database (submit save only), ReviewerManager,
 *                         EvaluationManager
 *
 * Removed from controller:
 *   ✗ Direct Database access for scores          → owned by EvaluationManager
 *   ✗ Reviewer instantiation and loop            → owned by ReviewerManager
 *   ✗ assignReview() calls                       → owned by ReviewerManager
 *   ✗ sendNotification() / notification routing  → owned by EvaluationManager + UI
 *   ✗ Validator as a separate lifeline           → validation inlined (1 check)
 *
 * The controller now makes exactly 4 calls for a valid submission:
 *   1. validate (inline)
 *   2. db.saveSubmission(data)
 *   3. reviewerManager.assignReviewers(submissionId)
 *   4. evaluationManager.evaluate(submissionId, reviewerIds)
 *   5. ui.notifyResearcher(outcome)
 *
 * INTERACTION COUNT:
 *   Baseline valid path: 7 tracked + N internal (where N = 2 reviewers × 2 calls)
 *   Optimised valid path: 5 tracked (all internal calls are owned by the responsible class)
 */
public class SubmissionController {

    private final Database db;
    private final ReviewerManager reviewerManager;
    private final EvaluationManager evaluationManager;

    // Interaction counter for Task 6 metrics
    private int interactionCount = 0;

    public SubmissionController(Database db) {
        NotificationService notifier = new NotificationService();
        this.db               = db;
        this.reviewerManager  = new ReviewerManager(db);
        this.evaluationManager = new EvaluationManager(db, notifier);
    }

    /**
     * DIAGRAM MESSAGE: submit(data)
     *
     * Optimised flow — controller only orchestrates at a high level.
     */
    public void submit(Data data, UI ui) {
        System.out.println("[SubmissionController] submit(data)");

        // OPTIMISED: validation inlined — no separate Validator lifeline message
        interactionCount++;
        if (data == null || data.content == null || data.content.isBlank()) {
            // R1: invalid — returnError
            System.out.println("[SubmissionController] alt [invalid format] → R1");
            interactionCount++;
            ui.returnError();
            return;
        }

        System.out.println("[SubmissionController] alt [valid format]");

        // DIAGRAM MESSAGE: saveSubmission(data) → DB
        interactionCount++;
        long submissionId = db.saveSubmission(data.content);
        System.out.println("  [Database] saveSubmission → id=" + submissionId);

        // OPTIMISED DIAGRAM MESSAGE: assignReviewers(submissionId)
        // Controller makes ONE call — ReviewerManager owns the rest
        interactionCount++;
        List<String> reviewerIds = reviewerManager.assignReviewers(submissionId);

        // OPTIMISED DIAGRAM MESSAGE: evaluate(submissionId, reviewerIds)
        // EvaluationManager owns scoring, DB persistence, decision, notification
        interactionCount++;
        String outcome = evaluationManager.evaluate(submissionId, reviewerIds);

        // DIAGRAM MESSAGE: notifyResearcher(outcome)
        interactionCount++;
        ui.notifyResearcher(outcome);
    }

    public int getInteractionCount() { return interactionCount; }
    public void resetInteractionCount() { interactionCount = 0; }
}
