package cos730;

import java.util.ArrayList;
import java.util.List;

/**
 * OPTIMISED: ReviewerManager
 *
 * CHANGE vs baseline:
 *   Baseline — ReviewerManager only returned a List<String> of filtered names
 *              back to SubmissionController, which then ran the assignReview()
 *              loop itself and held Reviewer objects. This split responsibility:
 *              ReviewerManager filtered, SubmissionController assigned.
 *
 *   Optimised — ReviewerManager fully owns the reviewer pipeline:
 *               1. fetchReviewers()           (from DB)
 *               2. filterConflicts()          (internal)
 *               3. checkWorkload()            (internal)
 *               4. assignReview loop          (internal — no loop in controller)
 *               5. Returns only reviewer IDs (List<String>) for EvaluationManager.
 *
 *   SubmissionController makes ONE call: assignReviewers(submissionId)
 *   and gets back a list of reviewer names — it never instantiates a Reviewer.
 *
 * OPTIMISATION: Single call into ReviewerManager replaces 3 cross-object
 * message steps in the baseline (getAvailableReviewers + loop + assignReview×N).
 */
public class ReviewerManager {

    private final Database db;

    public ReviewerManager(Database db) {
        this.db = db;
    }

    /**
     * OPTIMISED DIAGRAM MESSAGE: assignReviewers(submissionId)
     *
     * Fully owns: fetch → filter → workload check → assignment loop.
     * Returns reviewer IDs for EvaluationManager to use.
     */
    public List<String> assignReviewers(long submissionId) {
        System.out.println("  [ReviewerManager] assignReviewers(submissionId=" + submissionId + ")");

        // Internal: fetchReviewers() from DB
        List<String> reviewers = db.fetchReviewers();
        System.out.println("    → fetchReviewers(): " + reviewers);

        // Internal: filterConflicts()
        reviewers = filterConflicts(reviewers, submissionId);

        // Internal: checkWorkload()
        reviewers = checkWorkload(reviewers);

        // Internal: assignment loop — controller no longer does this
        for (String name : reviewers) {
            assignReview(name, submissionId);
        }

        System.out.println("  [ReviewerManager] → reviewerIds: " + reviewers);
        return reviewers;
    }

    private List<String> filterConflicts(List<String> reviewers, long submissionId) {
        System.out.println("    → filterConflicts(reviewerList)");
        return reviewers; // no conflicts in test data
    }

    private List<String> checkWorkload(List<String> reviewers) {
        System.out.println("    → checkWorkload(reviewerList)");
        return reviewers;
    }

    private void assignReview(String reviewerName, long submissionId) {
        System.out.println("    → assignReview(" + reviewerName + ")");
        // In a real system: update reviewer assignment table in DB
    }
}
