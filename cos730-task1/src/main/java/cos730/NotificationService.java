package cos730;

/**
 * LIFELINE: NotificationService
 *
 * Diagram messages (inside alt block):
 *   - notifyAcceptance()   [accepted]
 *   - notifyRejection()    [rejected]
 *   - notifyRevision()     [revision]
 */
public class NotificationService {

    // DIAGRAM MESSAGE: sendNotification()  — final message NotificationService → UI
    public void sendNotification(UI ui) {
        System.out.println("[NotificationService] sendNotification()");
        ui.sendNotification();
    }

    // DIAGRAM MESSAGE: notifyAcceptance()  — alt [accepted]
    public void notifyAcceptance() {
        System.out.println("  [NotificationService] notifyAcceptance()");
    }

    // DIAGRAM MESSAGE: notifyRejection()   — alt [rejected]
    public void notifyRejection() {
        System.out.println("  [NotificationService] notifyRejection()");
    }

    // DIAGRAM MESSAGE: notifyRevision()    — alt [revision]
    public void notifyRevision() {
        System.out.println("  [NotificationService] notifyRevision()");
    }
}
