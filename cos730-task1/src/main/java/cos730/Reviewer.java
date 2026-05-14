package cos730;

/**
 * LIFELINE: Reviewer
 * Diagram messages:
 *   - assignReview()    → reviewer acknowledges assignment
 *   - submitScore()     → reviewer returns an integer score
 */
public class Reviewer {

    private final String name;
    // Simulated score (in a real system this would come from reviewer input / UI)
    private static int scoreCounter = 7;

    public Reviewer(String name) {
        this.name = name;
    }

    // -----------------------------------------------------------------------
    // DIAGRAM MESSAGE: assignReview()
    // -----------------------------------------------------------------------
    public void assignReview() {
        System.out.println("  [Reviewer:" + name + "] assignReview()");
    }

    // -----------------------------------------------------------------------
    // DIAGRAM MESSAGE: submitScore()
    // -----------------------------------------------------------------------
    public int submitScore() {
        // Vary scores slightly so average / consensus logic is exercised
        int score = scoreCounter;
        scoreCounter = (scoreCounter >= 9) ? 7 : scoreCounter + 1;
        System.out.println("  [Reviewer:" + name + "] submitScore() → " + score);
        return score;
    }

    public String getName() { return name; }
}
