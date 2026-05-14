package cos730;

/**
 * OPTIMISED: NotificationService
 *
 * CHANGE vs baseline:
 *   Baseline — notifyAcceptance/Rejection/Revision() were triggered via
 *              EvaluationManager but the final sendNotification() back to the
 *              Researcher was still routed through SubmissionController → UI,
 *              meaning the controller mediated the notification chain.
 *   Optimised — NotificationService is called ONLY by EvaluationManager inside
 *               the determineOutcome() method. The controller receives a simple
 *               outcome string back, not individual notification calls.
 *
 * ALSO: notifyResearcher(outcome) is new — combines the final UI feedback
 * into the notification service rather than having the controller do it.
 */
public class NotificationService {

    // Called inside EvaluationManager.determineOutcome() alt block
    public void notifyAcceptance() {
        System.out.println("    [NotificationService] notifyAcceptance()");
    }

    public void notifyRejection() {
        System.out.println("    [NotificationService] notifyRejection()");
    }

    public void notifyRevision() {
        System.out.println("    [NotificationService] notifyRevision()");
    }
}
