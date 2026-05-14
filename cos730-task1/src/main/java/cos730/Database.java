package cos730;

import java.util.List;

/**
 * LIFELINE: Database
 *
 * Backed by a real SQLite file via {@link SQLiteDB}.
 * Diagram messages handled here:
 *   - saveSubmission(data)   → persists submission row, returns id
 *   - fetchReviewers()       → reads reviewer names from DB
 *   - saveScore(score)       → persists a reviewer's score
 *   - updateStatus(status)   → updates final decision on a submission
 */
public class Database {

    private final SQLiteDB db;
    // Track the most-recently saved submission so other lifelines can
    // reference it when saving scores (matches diagram's single active submission).
    private long currentSubmissionId = -1;

    public Database(SQLiteDB db) {
        this.db = db;
    }

    // -----------------------------------------------------------------------
    // DIAGRAM MESSAGE: saveSubmission(data)
    // -----------------------------------------------------------------------
    public void saveSubmission(Data data) {
        System.out.println("  [Database] saveSubmission(data)");
        currentSubmissionId = db.saveSubmission(data.content);
        System.out.println("            → persisted as submission id=" + currentSubmissionId);
    }

    // -----------------------------------------------------------------------
    // DIAGRAM MESSAGE: fetchReviewers()
    // -----------------------------------------------------------------------
    public List<String> fetchReviewers() {
        System.out.println("  [Database] fetchReviewers()");
        List<String> reviewers = db.fetchReviewers();
        System.out.println("            → fetched " + reviewers.size() + " reviewer(s): " + reviewers);
        return reviewers;
    }

    // -----------------------------------------------------------------------
    // DIAGRAM MESSAGE: saveScore(score)
    // -----------------------------------------------------------------------
    public void saveScore(String reviewerName, int score) {
        System.out.println("  [Database] saveScore(" + score + ") for reviewer=" + reviewerName);
        db.saveScore(currentSubmissionId, reviewerName, score);
    }

    // -----------------------------------------------------------------------
    // Helper: update the final decision status on the current submission
    // -----------------------------------------------------------------------
    public void updateStatus(String status) {
        System.out.println("  [Database] updateStatus('" + status + "') for submission id=" + currentSubmissionId);
        db.updateSubmissionStatus(currentSubmissionId, status);
    }

    // -----------------------------------------------------------------------
    // Accessors used by benchmarking / empirical evaluation
    // -----------------------------------------------------------------------
    public long getCurrentSubmissionId() { return currentSubmissionId; }
    public SQLiteDB getRawDb()            { return db; }
}
