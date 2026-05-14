package cos730;

/**
 * DATA ENTITY
 * Represents the research artefact submitted by the Researcher.
 * Diagram lifeline: carried as parameter in submitResearchOutput(data) → submit(data)
 */
public class Data {
    public String content;

    public Data(String content) {
        this.content = content;
    }
}
