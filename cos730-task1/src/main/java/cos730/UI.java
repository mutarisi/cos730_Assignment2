package cos730;

/**
 * LIFELINE: UI
 *
 * Represents the interface layer between the Researcher (actor) and the system.
 * Diagram messages originating here:
 *   - submitResearchOutput(data)  → Researcher triggers this
 *   - submit(data)                → UI calls SubmissionController
 * Diagram messages received here:
 *   - return error                → alt [invalid]
 *   - sendNotification()          → final message to Researcher
 */
public class UI {

    /**
     * Entry point: Researcher triggers submitResearchOutput(data).
     * UI wraps content into a Data object and delegates to SubmissionController.
     *
     * DIAGRAM MESSAGE: submitResearchOutput(data)  [Researcher → UI]
     * DIAGRAM MESSAGE: submit(data)                [UI → SubmissionController]
     */
    public void handleUserSubmission(SubmissionController controller,
                                     NotificationService notificationService,
                                     String content) {
        System.out.println("[Researcher] submitResearchOutput(data)");
        Data data = new Data(content);

        // DIAGRAM MESSAGE: submit(data)  [UI → SubmissionController]
        String result = controller.submit(data);

        // DIAGRAM: alt [invalid] — return error lands back at UI
        if (result.equals("invalid")) {
            returnError();
            return;
        }

        // DIAGRAM MESSAGE: sendNotification()  [NotificationService → UI]
        notificationService.sendNotification(this);
    }

    /**
     * DIAGRAM MESSAGE: return error   — alt [invalid]
     */
    public void returnError() {
        System.out.println("[UI] return error → displayed to Researcher");
    }

    /**
     * DIAGRAM MESSAGE: sendNotification()  — final message to Researcher
     */
    public void sendNotification() {
        System.out.println("[UI → Researcher] sendNotification()");
    }
}
