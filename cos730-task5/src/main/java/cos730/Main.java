package cos730;

/**
 * ENTRY POINT — Task 5: Optimised Implementation
 *
 * Identical test cases and benchmark structure as Task 1 (baseline)
 * so results are directly comparable for Task 6.
 *
 * Run this in Terminal 2 alongside Task 1 in Terminal 1.
 */
public class Main {

    public static void main(String[] args) {

        String dbFile = "cos730_optimised.db";
        SQLiteDB sqliteDB = new SQLiteDB(dbFile);
        Database db = new Database(sqliteDB);

        System.out.println("==========================================================");
        System.out.println(" COS730 Assignment 2 — Task 5: Optimised Implementation");
        System.out.println(" Database: " + dbFile);
        System.out.println("==========================================================\n");

        // -------------------------------------------------------------------
        // TEST CASE 1: Happy Path (Valid Submission)
        // -------------------------------------------------------------------
        System.out.println("----------------------------------------------------------");
        System.out.println("TEST CASE 1: Valid Research Submission");
        System.out.println("EXPECTED: Validate → DB Save → Assign Reviewers → Evaluate → Notify");
        System.out.println("----------------------------------------------------------");

        UI ui1 = new UI();
        SubmissionController ctrl1 = new SubmissionController(db);
        ui1.handleUserSubmission(ctrl1,
                "Cybersecurity in Banking: Real-time Fraud Detection using ML");

        System.out.println("\n[METRICS] Interaction count (Test 1): " + ctrl1.getInteractionCount());

        // -------------------------------------------------------------------
        // TEST CASE 2: Failure Path (Invalid Submission)
        // -------------------------------------------------------------------
        System.out.println("\n----------------------------------------------------------");
        System.out.println("TEST CASE 2: Invalid Research Submission (null content)");
        System.out.println("EXPECTED: Validate → returnError() → STOP");
        System.out.println("----------------------------------------------------------");

        UI ui2 = new UI();
        SubmissionController ctrl2 = new SubmissionController(db);
        ui2.handleUserSubmission(ctrl2, null);

        System.out.println("\n[METRICS] Interaction count (Test 2): " + ctrl2.getInteractionCount());

        // -------------------------------------------------------------------
        // BENCHMARK: 50 repeated valid submissions (same as baseline)
        // -------------------------------------------------------------------
        System.out.println("\n==========================================================");
        System.out.println(" BENCHMARK: 50 repeated valid submissions");
        System.out.println("==========================================================");

        int runs = 50;
        long totalTime = 0;
        int totalInteractions = 0;
        db.clearData();

        for (int i = 0; i < runs; i++) {
            db.clearData();
            Database freshDb = new Database(sqliteDB);
            SubmissionController ctrl = new SubmissionController(freshDb);
            UI benchUI = new UI();

            long start = System.nanoTime();
            benchUI.handleUserSubmission(ctrl, "Benchmark Submission #" + (i + 1));
            long elapsed = System.nanoTime() - start;

            totalTime += elapsed;
            totalInteractions += ctrl.getInteractionCount();
        }

        double avgMs = (totalTime / (double) runs) / 1_000_000.0;
        double avgInteractions = totalInteractions / (double) runs;

        System.out.println("\n[BENCHMARK RESULTS — OPTIMISED]");
        System.out.printf("  Runs              : %d%n", runs);
        System.out.printf("  Total time        : %.2f ms%n", totalTime / 1_000_000.0);
        System.out.printf("  Avg time per run  : %.3f ms%n", avgMs);
        System.out.printf("  Avg interactions  : %.1f per run%n", avgInteractions);
        System.out.println();
        System.out.println("  Compare these with Task 1 baseline values for Task 6.");
        System.out.println();
        System.out.println("  KEY CHANGES IN THIS OPTIMISED VERSION:");
        System.out.println("  - SubmissionController no longer touches Reviewer or Database for scores");
        System.out.println("  - ReviewerManager owns the full assignment pipeline (1 call vs loop)");
        System.out.println("  - collectScore() collapses submitScore+saveScore into 1 internal call");
        System.out.println("  - determineOutcome() replaces 3 hollow stubs (calculateAverage,");
        System.out.println("    checkConsensus, applyRules) with 1 decision-table method");
        System.out.println("  - NotificationService called by EvaluationManager, not the controller");
    }
}
