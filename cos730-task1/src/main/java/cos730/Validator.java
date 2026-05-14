package cos730;

/**
 * LIFELINE: Validator
 * Diagram message: validateFormat(data) → returns valid/invalid
 */
public class Validator {

    /**
     * DIAGRAM MESSAGE: validateFormat(data)
     * Returns "valid" if data and its content are non-null; "invalid" otherwise.
     */
    public String validateFormat(Data data) {
        System.out.println("  [Validator] validateFormat(data)");
        return (data != null && data.content != null && !data.content.isBlank())
                ? "valid"
                : "invalid";
    }
}
