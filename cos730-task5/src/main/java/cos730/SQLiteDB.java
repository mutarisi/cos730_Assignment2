package cos730;

import java.io.*;
import java.util.*;

/**
 * Lightweight SQLite wrapper using the sqlite3 CLI via ProcessBuilder.
 * No external JDBC jar required — uses the system-installed sqlite3 binary.
 */
public class SQLiteDB {

    private final String dbPath;

    public SQLiteDB(String dbPath) {
        this.dbPath = dbPath;
        initSchema();
    }

    // ---------------------------------------------------------------------------
    // Schema initialisation
    // ---------------------------------------------------------------------------
    private void initSchema() {
        String ddl =
            "CREATE TABLE IF NOT EXISTS submissions (" +
            "  id        INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  content   TEXT NOT NULL," +
            "  status    TEXT NOT NULL DEFAULT 'pending'," +
            "  created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
            ");" +
            "CREATE TABLE IF NOT EXISTS reviewers (" +
            "  id   INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  name TEXT NOT NULL UNIQUE" +
            ");" +
            "CREATE TABLE IF NOT EXISTS scores (" +
            "  id            INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  submission_id INTEGER NOT NULL," +
            "  reviewer_name TEXT NOT NULL," +
            "  score         INTEGER NOT NULL," +
            "  created_at    DATETIME DEFAULT CURRENT_TIMESTAMP," +
            "  FOREIGN KEY (submission_id) REFERENCES submissions(id)" +
            ");" +
            // Seed reviewers once
            "INSERT OR IGNORE INTO reviewers (name) VALUES ('Reviewer_1');" +
            "INSERT OR IGNORE INTO reviewers (name) VALUES ('Reviewer_2');";

        execute(ddl);
    }

    // ---------------------------------------------------------------------------
    // Public data-access methods (called by Database lifeline)
    // ---------------------------------------------------------------------------

    /** Persist a submission and return its generated row id. */
    public long saveSubmission(String content) {
        // Insert and immediately retrieve the last inserted rowid
        String sql = "INSERT INTO submissions (content, status) VALUES ('" +
                     escape(content) + "', 'pending'); SELECT last_insert_rowid();";
        String result = query(sql).trim();
        return result.isEmpty() ? -1 : Long.parseLong(result);
    }

    /** Fetch available reviewer names (simulates fetchReviewers()). */
    public List<String> fetchReviewers() {
        String result = query("SELECT name FROM reviewers;");
        List<String> names = new ArrayList<>();
        for (String line : result.split("\n")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) names.add(trimmed);
        }
        return names;
    }

    /** Persist a reviewer score for a submission. */
    public void saveScore(long submissionId, String reviewerName, int score) {
        String sql = "INSERT INTO scores (submission_id, reviewer_name, score) VALUES (" +
                     submissionId + ", '" + escape(reviewerName) + "', " + score + ");";
        execute(sql);
    }

    /** Update the final decision on a submission. */
    public void updateSubmissionStatus(long submissionId, String status) {
        String sql = "UPDATE submissions SET status = '" + escape(status) +
                     "' WHERE id = " + submissionId + ";";
        execute(sql);
    }

    /** Retrieve all scores for a submission (used in empirical comparison). */
    public List<Integer> getScores(long submissionId) {
        String result = query("SELECT score FROM scores WHERE submission_id = " + submissionId + ";");
        List<Integer> scores = new ArrayList<>();
        for (String line : result.split("\n")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) scores.add(Integer.parseInt(trimmed));
        }
        return scores;
    }

    // ---------------------------------------------------------------------------
    // Low-level SQLite CLI helpers
    // ---------------------------------------------------------------------------

    /** Execute a SQL statement (no result needed). */
    public void execute(String sql) {
        runSqlite(sql, false);
    }

    /** Execute a SQL query and return the output as a String. */
    public String query(String sql) {
        return runSqlite(sql, true);
    }

    private String runSqlite(String sql, boolean captureOutput) {
        try {
            ProcessBuilder pb = new ProcessBuilder("sqlite3", dbPath);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            // Write SQL to stdin
            try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(process.getOutputStream()))) {
                writer.println(sql);
                writer.println(".quit");
            }

            // Capture stdout
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            process.waitFor();
            return captureOutput ? output.toString() : "";

        } catch (Exception e) {
            System.err.println("[SQLiteDB ERROR] " + e.getMessage());
            return "";
        }
    }

    /** Basic SQL injection guard — escape single quotes. */
    private String escape(String s) {
        return s == null ? "" : s.replace("'", "''");
    }

    /** Utility: drop all data (used between test runs for benchmarking). */
    public void clearData() {
        execute("DELETE FROM scores; DELETE FROM submissions;");
    }

    public String getDbPath() { return dbPath; }
}
