# COS730 Assignment 2 — Task 1: Baseline Implementation

## Overview
Java implementation of the Intelligent Submission and Review System as specified
in the sequence diagram. No optimisations — exact structural fidelity to the diagram.

## Requirements
- Java 21 (or any JDK ≥ 11)
- `sqlite3` CLI installed (`sudo apt install sqlite3` on Ubuntu)

## How to Run
```bash
chmod +x run.sh
./run.sh
```
Or manually:
```bash
javac -d out src/main/java/cos730/*.java
java -cp out cos730.Main
```

## File Structure
```
src/main/java/cos730/
├── Main.java                  — Entry point; Researcher actor; 2 test cases + benchmark
├── Data.java                  — Data entity (submitted artefact)
├── UI.java                    — Lifeline: UI
├── SubmissionController.java  — Lifeline: SubmissionController (central orchestrator)
├── Validator.java             — Lifeline: Validator
├── Database.java              — Lifeline: Database (backed by real SQLite)
├── ReviewerManager.java       — Lifeline: ReviewerManager
├── Reviewer.java              — Lifeline: Reviewer
├── EvaluationManager.java     — Lifeline: EvaluationManager
├── NotificationService.java   — Lifeline: NotificationService
└── SQLiteDB.java              — SQLite CLI wrapper (no external JAR needed)
```

## Diagram Traceability
Every class maps to a named lifeline in the sequence diagram.
Every method maps to a named message arrow.
Every `alt`/`loop` block is annotated with `DIAGRAM:` comments in the code.

## Database
- File: `cos730_baseline.db` (created automatically in the working directory)
- Tables: `submissions`, `reviewers`, `scores`
- Reviewers seeded on first run: `Reviewer_1`, `Reviewer_2`

## Baseline Metrics (Task 6 reference)
Run the program to see benchmark output:
- **Avg interactions per run**: 7
- **Avg execution time per run**: ~36 ms (includes SQLite I/O via CLI subprocess)

These are your **BASELINE** values for Task 6 comparison.
