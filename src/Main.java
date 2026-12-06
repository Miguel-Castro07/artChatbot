import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {
    public static void main(String[] args) throws IOException {
        // Optional argument: path to a different knowledge base file
        String knowledgeBase = args.length > 0 ? args[0]
                                               : ArtChatbot.KNOWLEDGE_BASE_FILE;

        Chatbot chatbot = new ArtChatbot();

        if (chatbot.loadFromFile(knowledgeBase) < 0) {
            System.out.println("Could not read " + knowledgeBase);
            return;
        }

        System.out.println(chatbot.getName() + ": "
                           + chatbot.getIntroduction() + "\n");

        BufferedReader input = new BufferedReader(
            new InputStreamReader(System.in));
        while (true) {
            System.out.print("You: ");
            String text = input.readLine();
            if (text == null) {
                break;
            }
            text = text.trim();
            if (text.equalsIgnoreCase("exit") || text.equalsIgnoreCase("quit")) {
                break;
            }
            if (!text.isEmpty()) {
                System.out.println(chatbot.getName() + ": "
                                   + chatbot.respond(text) + "\n");
            }
        }

        System.out.println(chatbot.getName() + ": See you later!");
    }
}
