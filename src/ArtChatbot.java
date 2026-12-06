// Chatbot that answers questions about art movements
public class ArtChatbot extends Chatbot {
    public static final String KNOWLEDGE_BASE_FILE = "data/knowledge-base.txt";

    public ArtChatbot() {
        super("ArtBot");
    }

    // Overload: same bot under a different name
    public ArtChatbot(String name) {
        super(name);
    }

    @Override
    public String getIntroduction() {
        return "Hi! I'm " + getName() + ". Ask me about the characteristics, "
               + "artists, period, famous works or origin of the Renaissance, "
               + "Baroque, Impressionism, Expressionism, Cubism or Surrealism. "
               + "Type \"exit\" to leave.";
    }

    @Override
    public String getFallbackResponse() {
        return "Sorry, I didn't get that. Try asking about an art movement, "
               + "for example: \"who were the Baroque artists?\"";
    }

    @Override
    public String toString() {
        return "Art movements chatbot: " + super.toString();
    }
}
