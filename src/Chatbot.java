import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Random;

// Generic keyword-based chatbot. Subclasses define the topic by providing an
// introduction and a fallback response; the knowledge itself comes from a
// text file (see loadFromFile).
public abstract class Chatbot {
    private static final int MAX_INTENTS = 100;

    // =========================================================================
    // Data
    // =========================================================================

    private String name;

    // Knowledge base
    private Intent[] intents;
    private int intentCount;

    private Random random;

    // =========================================================================

    public Chatbot(String name) {
        reset(name);
    }

    // Sets the name and clears the knowledge base
    public Chatbot reset(String name) {
        this.name = name;
        this.intents = new Intent[MAX_INTENTS];
        this.intentCount = 0;
        this.random = new Random();
        return this;
    }

    // Returns the intent's index, or -1 if there is no room left
    public int addIntent(Intent intent) {
        if (intent == null || intentCount >= MAX_INTENTS) {
            return -1;
        }
        intents[intentCount] = intent;
        intentCount++;
        return intentCount - 1;
    }

    // Overload
    public int addIntent(String name, String[] tokens, String[] responses) {
        return addIntent(new Intent(name, tokens, responses));
    }

    // =========================================================================
    // Fixed messages (defined by each subclass)
    // =========================================================================

    // Shown when the conversation starts
    public abstract String getIntroduction();

    // Used when no intent matches the user's message
    public abstract String getFallbackResponse();

    // =========================================================================
    // Answering the user
    // =========================================================================

    // Index of the intent whose tokens appear most often in the message, or
    // -1 if none of them match. On a tie, the intent listed first wins.
    public int findBestIntent(Message message) {
        int best = -1;
        int mostMatches = 0;
        for (int i = 0; i < intentCount; i++) {
            int matches = intents[i].countMatches(message);
            if (matches > mostMatches) {
                best = i;
                mostMatches = matches;
            }
        }
        return best;
    }

    public String respond(Message message) {
        int index = findBestIntent(message);
        if (index < 0) {
            return getFallbackResponse();
        }
        return intents[index].pickResponse(random);
    }

    // Overload
    public String respond(String text) {
        return respond(new Message(text));
    }

    private boolean isValidIndex(int index) {
        return index >= 0 && index < intentCount;
    }

    // Name followed by the list of intents
    @Override
    public String toString() {
        String result = name + " - " + intentCount + " intents";
        for (int i = 0; i < intentCount; i++) {
            result += "\n  " + intents[i];
        }
        return result;
    }

    // =========================================================================
    // Knowledge base file
    // =========================================================================
    // Format:
    //     INTENT;Name of the intent
    //     TOKENS;token1,token2,...
    //     RESPONSE;Text of one response   (one line per response)
    // Each INTENT line starts a new intent; the TOKENS and RESPONSE lines that
    // follow belong to it. Blank lines and lines starting with # are ignored.

    // Returns the number of intents written, or -1 on error
    public int saveToFile(String path) {
        try (PrintWriter writer = new PrintWriter(
                 new FileWriter(path, StandardCharsets.UTF_8))) {
            for (int i = 0; i < intentCount; i++) {
                writer.println("INTENT;" + intents[i].getName());
                writer.println("TOKENS;" + intents[i].getTokensAsString());
                for (int j = 0; j < intents[i].getResponseCount(); j++) {
                    writer.println("RESPONSE;" + intents[i].getResponse(j));
                }
                writer.println();
            }
        } catch (IOException e) {
            return -1;
        }
        return intentCount;
    }

    // Replaces the current knowledge base with the one in the file.
    // Returns the number of intents loaded, or -1 if the file can't be read
    // or is malformed (in which case the current knowledge base is kept).
    public int loadFromFile(String path) {
        Intent[] loaded = new Intent[MAX_INTENTS];
        int loadedCount = 0;

        try (BufferedReader reader = new BufferedReader(
                 new FileReader(path, StandardCharsets.UTF_8))) {
            Intent current = null;

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                // [0] record type  [1] content
                String[] fields = line.split(";", 2);
                String type = fields[0].trim().toUpperCase();

                if (fields.length < 2) {
                    return -1;
                } else if (type.equals("INTENT")) {
                    if (loadedCount >= MAX_INTENTS) {
                        return -1;
                    }
                    current = new Intent(fields[1].trim());
                    loaded[loadedCount] = current;
                    loadedCount++;
                } else if (current == null) {
                    // TOKENS or RESPONSE before the first INTENT
                    return -1;
                } else if (type.equals("TOKENS")) {
                    String[] tokens = fields[1].split(",");
                    for (int i = 0; i < tokens.length; i++) {
                        current.addToken(tokens[i]);
                    }
                } else if (type.equals("RESPONSE")) {
                    current.addResponse(fields[1]);
                } else {
                    return -1;
                }
            }
        } catch (IOException e) {
            return -1;
        }

        intents = loaded;
        intentCount = loadedCount;
        return intentCount;
    }

    // =========================================================================
    // Getters
    // =========================================================================

    public String getName() {
        return name;
    }

    // Returns null if there is no intent at that index
    public Intent getIntent(int index) {
        if (!isValidIndex(index)) {
            return null;
        }
        return intents[index];
    }

    public int getIntentCount() {
        return intentCount;
    }

    // =========================================================================
    // Setters
    // =========================================================================

    public String setName(String name) {
        this.name = name;
        return name;
    }

    // Replaces an existing intent; returns null if the index is invalid
    public Intent setIntent(int index, Intent intent) {
        if (!isValidIndex(index)) {
            return null;
        }
        intents[index] = intent;
        return intent;
    }
}
