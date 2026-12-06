import java.util.Random;

// Something the user may want to ask about, e.g. "Artists of Cubism".
// An intent has a set of keywords (tokens) that identify it and a few
// possible responses, one of which is picked at random.
public class Intent {
    private static final int MAX_TOKENS = 30;
    private static final int MAX_RESPONSES = 10;

    // =========================================================================
    // Data
    // =========================================================================

    private String name;

    private String[] tokens;
    private int tokenCount;

    private String[] responses;
    private int responseCount;

    // =========================================================================

    public Intent(String name) {
        reset(name);
    }

    // Overload: build a complete intent in one call
    public Intent(String name, String[] tokens, String[] responses) {
        reset(name);
        for (int i = 0; i < tokens.length; i++) {
            addToken(tokens[i]);
        }
        for (int i = 0; i < responses.length; i++) {
            addResponse(responses[i]);
        }
    }

    // Empty intent with no name
    public Intent() {
        reset("");
    }

    // Sets the name and clears all tokens and responses
    public Intent reset(String name) {
        this.name = name;
        this.tokens = new String[MAX_TOKENS];
        this.tokenCount = 0;
        this.responses = new String[MAX_RESPONSES];
        this.responseCount = 0;
        return this;
    }

    // Returns the token's index, or -1 if it is empty or there is no room left
    public int addToken(String token) {
        token = Message.normalize(token);
        if (token.isEmpty() || tokenCount >= MAX_TOKENS) {
            return -1;
        }
        tokens[tokenCount] = token;
        tokenCount++;
        return tokenCount - 1;
    }

    // Returns the response's index, or -1 if it is blank or there is no room
    // left
    public int addResponse(String response) {
        if (response == null || response.isBlank()
            || responseCount >= MAX_RESPONSES) {
            return -1;
        }
        responses[responseCount] = response.trim();
        responseCount++;
        return responseCount - 1;
    }

    // =========================================================================
    // Matching and answering
    // =========================================================================

    // How many of this intent's tokens appear in the message
    public int countMatches(Message message) {
        int matches = 0;
        for (int i = 0; i < tokenCount; i++) {
            if (message.contains(tokens[i])) {
                matches++;
            }
        }
        return matches;
    }

    // Overload
    public int countMatches(String text) {
        return countMatches(new Message(text));
    }

    // One of the responses, chosen at random. Returns "" if there are none.
    public String pickResponse(Random random) {
        if (responseCount == 0) {
            return "";
        }
        return responses[random.nextInt(responseCount)];
    }

    // Overload
    public String pickResponse() {
        return pickResponse(new Random());
    }

    // "Artists of Cubism [artist, artists, who, cubism] (2 responses)"
    @Override
    public String toString() {
        return name + " [" + getTokensAsString().replace(",", ", ") + "] ("
               + responseCount + " responses)";
    }

    // =========================================================================
    // Getters
    // =========================================================================

    public String getName() {
        return name;
    }

    // Returns null if there is no token at that index
    public String getToken(int index) {
        if (index < 0 || index >= tokenCount) {
            return null;
        }
        return tokens[index];
    }

    public int getTokenCount() {
        return tokenCount;
    }

    // Comma-separated tokens, in the same format used by the knowledge base
    public String getTokensAsString() {
        String result = "";
        for (int i = 0; i < tokenCount; i++) {
            if (i > 0) {
                result += ",";
            }
            result += tokens[i];
        }
        return result;
    }

    // Returns null if there is no response at that index
    public String getResponse(int index) {
        if (index < 0 || index >= responseCount) {
            return null;
        }
        return responses[index];
    }

    public int getResponseCount() {
        return responseCount;
    }

    // =========================================================================
    // Setters
    // =========================================================================

    public String setName(String name) {
        this.name = name;
        return name;
    }

    // Replaces an existing token; returns null if the index is invalid
    public String setToken(int index, String token) {
        if (index < 0 || index >= tokenCount) {
            return null;
        }
        tokens[index] = Message.normalize(token);
        return tokens[index];
    }

    // Replaces an existing response; returns null if the index is invalid
    public String setResponse(int index, String response) {
        if (index < 0 || index >= responseCount) {
            return null;
        }
        responses[index] = response;
        return response;
    }
}
