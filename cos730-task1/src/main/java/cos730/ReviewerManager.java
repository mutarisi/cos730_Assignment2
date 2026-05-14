package cos730;

import java.util.List;

/**
 * LIFELINE: ReviewerManager
 *
 * Diagram messages:
 *   - getAvailableReviewers()            → orchestrates sub-calls below
 *   - fetchReviewers()                   → delegated to Database
 *   - filterConflicts(reviewerList)      → internal filtering
 *   - checkWorkload(reviewerList)        → internal filtering
 *   Returns: filteredReviewers list back to SubmissionController
 *
 * NOTE (Task 2 flag): ReviewerManager calls back into Database directly,
 * creating tight coupling.  It also owns filtering AND workload logic —
 * a responsibility allocation issue flagged for Task 2.
 */
public class ReviewerManager {

    private final Database db;

    public ReviewerManager(Database db) {
        this.db = db;
    }

    // -----------------------------------------------------------------------
    // DIAGRAM MESSAGE: getAvailableReviewers()
    // -----------------------------------------------------------------------
    public List<String> getAvailableReviewers() {
        System.out.println("  [ReviewerManager] getAvailableReviewers()");

        // DIAGRAM MESSAGE: fetchReviewers() → Database
        List<String> list = db.fetchReviewers();

        // DIAGRAM MESSAGE: filterConflicts(reviewerList)
        list = filterConflicts(list);

        // DIAGRAM MESSAGE: checkWorkload(reviewerList)
        list = checkWorkload(list);

        System.out.println("  [ReviewerManager] → filteredReviewers: " + list);
        return list;
    }

    // -----------------------------------------------------------------------
    // DIAGRAM MESSAGE: filterConflicts(reviewerList)
    // (Baseline: no-op — all reviewers pass)
    // -----------------------------------------------------------------------
    private List<String> filterConflicts(List<String> list) {
        System.out.println("  [ReviewerManager] filterConflicts(reviewerList)");
        return list; // no conflicts in baseline data
    }

    // -----------------------------------------------------------------------
    // DIAGRAM MESSAGE: checkWorkload(reviewerList)
    // (Baseline: no-op — all reviewers are available)
    // -----------------------------------------------------------------------
    private List<String> checkWorkload(List<String> list) {
        System.out.println("  [ReviewerManager] checkWorkload(reviewerList)");
        return list;
    }
}
