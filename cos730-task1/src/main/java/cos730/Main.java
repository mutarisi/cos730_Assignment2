package cos730;

/**
 * ENTRY POINT — Researcher (Actor)
 *
 * Executes two functional test cases exactly as described in the assignment:
 *   Test 1: Happy Path  — valid submission → full workflow
 *   Test 2: Failure Path — null submission → error returned
 *
 * Also runs a lightweight benchmark (50 repetitions) to capture
 * execution-time metrics for Task 6 (Empirical Evaluation).
 */
public class Main {

    public static void main(String[] args) {

        // -------------------------------------------------------------------
        // Setup: single shared SQLite database
        // -------------------------------------------------------------------
        String dbFile = "cos730_baseline.db";
        SQLiteDB sqliteDB = new SQLiteDB(dbFile);

        System.out.println("==========================================================");
        System.out.println(" COS730 Assignment 2 — Task 1: Baseline Implementation");
        System.out.println(" Database: " + sqliteDB.getDbPath());
        System.out.println("==========================================================\n");

        // -------------------------------------------------------------------
        // TEST CASE 1: Happy Path (Valid Submission)
        // -------------------------------------------------------------------
        System.out.println("----------------------------------------------------------");
        System.out.println("TEST CASE 1: Valid Research Submission");
        System.out.println("EXPECTED: Validate → DB Save → Assign 2 Reviewers → Evaluate → Notify");
        System.out.println("----------------------------------------------------------");

        UI ui1 = new UI();
        SubmissionController ctrl1 = new SubmissionController(sqliteDB);
        ui1.handleUserSubmission(ctrl1, ctrl1.getNotificationService(),
                "Cybersecurity in Banking: Real-time Fraud Detection using ML");

        System.out.println("\n[METRICS] Interaction count (Test 1): " + ctrl1.getInteractionCount());

        // -------------------------------------------------------------------
        // TEST CASE 2: Failure Path (Invalid / Null Submission)
        // -------------------------------------------------------------------
        System.out.println("\n----------------------------------------------------------");
        System.out.println("TEST CASE 2: Invalid Research Submission (null content)");
        System.out.println("EXPECTED: Validate → return error → STOP");
        System.out.println("----------------------------------------------------------");

        UI ui2 = new UI();
        SubmissionController ctrl2 = new SubmissionController(sqliteDB);
        ui2.handleUserSubmission(ctrl2, ctrl2.getNotificationService(), null);

        System.out.println("\n[METRICS] Interaction count (Test 2): " + ctrl2.getInteractionCount());

        // -------------------------------------------------------------------
        // BENCHMARK: 50 warm runs for Task 6 timing metrics
        // -------------------------------------------------------------------
        System.out.println("\n==========================================================");
        System.out.println(" BENCHMARK: 50 repeated valid submissions");
        System.out.println("==========================================================");

        int runs = 50;
        long totalTime = 0;
        int totalInteractions = 0;
        sqliteDB.clearData(); // fresh slate for clean metrics

        for (int i = 0; i < runs; i++) {
            sqliteDB.clearData();
            SubmissionController ctrl = new SubmissionController(sqliteDB);
            UI benchUI = new UI();

            long start = System.nanoTime();
            benchUI.handleUserSubmission(ctrl, ctrl.getNotificationService(), "Benchmark Submission #" + (i + 1));
            long elapsed = System.nanoTime() - start;

            totalTime += elapsed;
            totalInteractions += ctrl.getInteractionCount();
        }

        double avgMs = (totalTime / (double) runs) / 1_000_000.0;
        double avgInteractions = totalInteractions / (double) runs;

        System.out.println("\n[BENCHMARK RESULTS — BASELINE]");
        System.out.printf("  Runs              : %d%n", runs);
        System.out.printf("  Total time        : %.2f ms%n", totalTime / 1_000_000.0);
        System.out.printf("  Avg time per run  : %.3f ms%n", avgMs);
        System.out.printf("  Avg interactions  : %.1f per run%n", avgInteractions);
        System.out.println("\n  Save these numbers — they are your Task 6 BASELINE values.");
    }
}
