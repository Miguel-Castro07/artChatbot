import java.text.Normalizer;

// A sentence typed by the user, split into normalized words
public class Message {
    private static final int MAX_WORDS = 100;

    // =========================================================================
    // Data
    // =========================================================================

    // Text exactly as the user typed it
    private String text;

    private String[] words;
    private int wordCount;

    // =========================================================================

    public Message(String text) {
        setText(text);
    }

    // Empty message
    public Message() {
        setText("");
    }

    // =========================================================================
    // Word splitting
    // =========================================================================

    private void splitWords() {
        words = new String[MAX_WORDS];
        wordCount = 0;

        String normalized = normalize(text);
        if (normalized.isEmpty()) {
            return;
        }
        String[] parts = normalized.split(" ");
        for (int i = 0; i < parts.length && i < MAX_WORDS; i++) {
            words[wordCount] = parts[i];
            wordCount++;
        }
    }

    // Lowercase, strip accents and turn anything that isn't a letter or a
    // digit into a single space. "Who painted Guernica?" -> "who painted guernica"
    public static String normalize(String text) {
        if (text == null) {
            return "";
        }

        String withoutAccents = Normalizer.normalize(text.toLowerCase(),
                                                     Normalizer.Form.NFD)
                                          .replaceAll("\\p{M}", "");
        return withoutAccents.replaceAll("[^a-z0-9]+", " ").trim();
    }

    // =========================================================================
    // Queries
    // =========================================================================

    public boolean contains(String word) {
        String target = normalize(word);
        for (int i = 0; i < wordCount; i++) {
            if (words[i].equals(target)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return text;
    }

    // =========================================================================
    // Getters
    // =========================================================================

    public String getText() {
        return text;
    }

    // Returns null if there is no word at that index
    public String getWord(int index) {
        if (index < 0 || index >= wordCount) {
            return null;
        }
        return words[index];
    }

    public int getWordCount() {
        return wordCount;
    }

    // =========================================================================
    // Setters
    // =========================================================================

    public String setText(String text) {
        if (text == null) {
            text = "";
        }
        this.text = text;
        splitWords();
        return text;
    }
}
