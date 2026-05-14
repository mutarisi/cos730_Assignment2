package cos730;

import java.util.List;

/**
 * LIFELINE: SubmissionController
 *
 * Central orchestrator of the submission workflow.
 * Diagram messages it sends:
 *   - validateFormat(data)        → Validator
 *   - saveSubmission(data)        → Database        [alt valid]
 *   - getAvailableReviewers()     → ReviewerManager [alt valid]
 *   loop [assign reviewers]:
 *     - assignReview()            → Reviewer
 *   - startEvaluation()           → EvaluationManager
 *   - sendNotification()          → UI (final)
 *   - return error                → UI              [alt invalid]
 *
 * NOTE (Task 2 flag): SubmissionController does reviewer instantiation,
 * loop control, AND evaluation dispatch — a responsibility overload that
 * will be addressed in Task 4/5.
 */
public class SubmissionController {

    private final Validator validator;
    private final Database db;
    private final ReviewerManager reviewerManager;
    private final NotificationService notificationService;
    private final EvaluationManager evaluationManager;

    // Interaction counter — used for empirical metrics (Task 6)
    private int interactionCount = 0;

    public SubmissionController(SQLiteDB sqliteDB) {
        this.db                  = new Database(sqliteDB);
        this.validator           = new Validator();
        this.reviewerManager     = new ReviewerManager(db);
        this.notificationService = new NotificationService();
        this.evaluationManager   = new EvaluationManager(db, notificationService);
    }

    // -----------------------------------------------------------------------
    // DIAGRAM MESSAGE: submit(data)  [UI → SubmissionController]
    // Returns "invalid" so UI can handle return error itself, or "ok" on success.
    // -----------------------------------------------------------------------
    public String submit(Data data) {
        System.out.println("[SubmissionController] submit(data)");

        // DIAGRAM MESSAGE: validateFormat(data)
        interactionCount++;
        String status = validator.validateFormat(data);

        // ---- DIAGRAM: alt [invalid] ----------------------------------------
        if (status.equals("invalid")) {
            System.out.println("[SubmissionController] alt [invalid]");
            // Return result to UI — UI is responsible for showing the error
            return "invalid";
        }

        // ---- DIAGRAM: alt [valid] ------------------------------------------
        System.out.println("[SubmissionController] alt [valid]");

        // DIAGRAM MESSAGE: saveSubmission(data)
        interactionCount++;
        db.saveSubmission(data);

        // DIAGRAM MESSAGE: getAvailableReviewers()
        interactionCount++;
        List<String> names = reviewerManager.getAvailableReviewers();

        // ---- DIAGRAM: loop [assign reviewers] ------------------------------
        for (String name : names) {
            Reviewer r = new Reviewer(name);
            // DIAGRAM MESSAGE: assignReview()
            interactionCount++;
            r.assignReview();
        }

        // DIAGRAM MESSAGE: startEvaluation()  — no parameters per diagram
        interactionCount++;
        evaluationManager.startEvaluation();

        return "ok";
    }

    // -----------------------------------------------------------------------
    // Metrics accessor for Task 6
    // -----------------------------------------------------------------------
    public int getInteractionCount() { return interactionCount; }
    public void resetInteractionCount() { interactionCount = 0; }
    public NotificationService getNotificationService() { return notificationService; }
}
