package cos730;

/**
 * OPTIMISED: UI
 *
 * CHANGE vs baseline:
 *   Baseline — UI.sendNotification() was called as a final message from
 *              SubmissionController, making the controller a notification mediator.
 *   Optimised — UI.notifyResearcher(outcome) receives the outcome string directly.
 *              The controller simply passes back what EvaluationManager returned —
 *              no decision logic or notification routing in the controller.
 */
public class UI {

    /**
     * DIAGRAM MESSAGE: submitResearchOutput(data) [Researcher → UI]
     * DIAGRAM MESSAGE: submit(data)               [UI → SubmissionController]
     */
    public void handleUserSubmission(SubmissionController controller, String content) {
        System.out.println("[Researcher] submitResearchOutput(data)");
        Data data = new Data(content);
        controller.submit(data, this);
    }

    /**
     * DIAGRAM MESSAGE: returnError()  — alt [invalid format / R1]
     */
    public void returnError() {
        System.out.println("[UI] returnError() → displayed to Researcher");
    }

    /**
     * OPTIMISED DIAGRAM MESSAGE: notifyResearcher(outcome)
     *
     * Replaces baseline's generic sendNotification().
     * Now carries the actual outcome so the UI can display context.
     */
    public void notifyResearcher(String outcome) {
        System.out.println("[UI → Researcher] notifyResearcher(outcome='" + outcome + "')");
    }
}
