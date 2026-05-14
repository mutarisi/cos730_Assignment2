package cos730;

import java.util.List;

/**
 * OPTIMISED: Database
 *
 * CHANGE vs baseline:
 *   Baseline — Database was directly accessed by SubmissionController,
 *              ReviewerManager, AND EvaluationManager (three owners, tight coupling).
 *   Optimised — Database is accessed ONLY by ReviewerManager (for reviewer data)
 *               and EvaluationManager (for score + submission persistence).
 *               SubmissionController never touches Database directly.
 *
 * This improves cohesion: each class that owns a workflow step also owns
 * its persistence, rather than the controller coordinating DB calls.
 */
public class Database {

    private final SQLiteDB db;
    private long currentSubmissionId = -1;

    public Database(SQLiteDB db) {
        this.db = db;
        initSchema();
    }

    private void initSchema() {
        db.execute(
            "CREATE TABLE IF NOT EXISTS submissions (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  content TEXT NOT NULL," +
            "  status TEXT NOT NULL DEFAULT 'pending'," +
            "  created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
            ");" +
            "CREATE TABLE IF NOT EXISTS reviewers (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  name TEXT NOT NULL UNIQUE" +
            ");" +
            "CREATE TABLE IF NOT EXISTS scores (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  submission_id INTEGER NOT NULL," +
            "  reviewer_name TEXT NOT NULL," +
            "  score INTEGER NOT NULL," +
            "  created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
            "  FOREIGN KEY (submission_id) REFERENCES submissions(id)" +
            ");" +
            "INSERT OR IGNORE INTO reviewers (name) VALUES ('Reviewer_1');" +
            "INSERT OR IGNORE INTO reviewers (name) VALUES ('Reviewer_2');"
        );
    }

    // Called by ReviewerManager only
    public List<String> fetchReviewers() {
        String result = db.query("SELECT name FROM reviewers;");
        List<String> names = new java.util.ArrayList<>();
        for (String line : result.split("\n")) {
            String t = line.trim();
            if (!t.isEmpty()) names.add(t);
        }
        return names;
    }

    // Called by SubmissionController (single save, returns id)
    public long saveSubmission(String content) {
        String sql = "INSERT INTO submissions (content, status) VALUES ('" +
                     escape(content) + "', 'pending'); SELECT last_insert_rowid();";
        String result = db.query(sql).trim();
        currentSubmissionId = result.isEmpty() ? -1 : Long.parseLong(result);
        return currentSubmissionId;
    }

    // Called by EvaluationManager only — owns its own score persistence
    public void saveScore(long submissionId, String reviewerName, int score) {
        db.execute(
            "INSERT INTO scores (submission_id, reviewer_name, score) VALUES (" +
            submissionId + ", '" + escape(reviewerName) + "', " + score + ");"
        );
    }

    // Called by EvaluationManager to finalise decision
    public void updateStatus(long submissionId, String status) {
        db.execute(
            "UPDATE submissions SET status = '" + escape(status) +
            "' WHERE id = " + submissionId + ";"
        );
    }

    public List<Integer> getScores(long submissionId) {
        String result = db.query("SELECT score FROM scores WHERE submission_id = " + submissionId + ";");
        List<Integer> scores = new java.util.ArrayList<>();
        for (String line : result.split("\n")) {
            String t = line.trim();
            if (!t.isEmpty()) scores.add(Integer.parseInt(t));
        }
        return scores;
    }

    public void clearData() {
        db.execute("DELETE FROM scores; DELETE FROM submissions;");
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("'", "''");
    }
}
