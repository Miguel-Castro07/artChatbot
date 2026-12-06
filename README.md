# ArtBot: a keyword-based chatbot in Java

ArtBot is a small command-line chatbot that answers questions about six art movements: the **Renaissance**, **Baroque**, **Impressionism**, **Expressionism**, **Cubism** and **Surrealism**. For each one, it can talk about the main characteristics, the artists, the time period, famous works and where the movement started.

I built it as a project for the Object-Oriented Programming course in my Software Engineering degree at PUC. The goal was to apply core OOP ideas (abstraction, inheritance, encapsulation, method overloading and overriding) to something you can actually talk to. It is written in plain Java with no external libraries.

## Demo

```text
ArtBot: Hi! I'm ArtBot. Ask me about the characteristics, artists, period, famous works
        or origin of the Renaissance, Baroque, Impressionism, Expressionism, Cubism or
        Surrealism. Type "exit" to leave.

You: who were the cubist painters?
ArtBot: Pablo Picasso and Georges Braque are the founders. Juan Gris, Fernand Léger and
        Robert Delaunay also stood out.

You: when did the renaissance start
ArtBot: It began around 1400 in Italy and lasted until the mid-16th century, when it gave
        way to Mannerism.

You: where did the baroque start
ArtBot: It was born in Rome and spread to Spain, Flanders, the Netherlands and the
        colonies, including Brazil.

You: what's the weather like?
ArtBot: Sorry, I didn't get that. Try asking about an art movement, for example: "who were
        the Baroque artists?"
```

## Running it

You only need a JDK (version 11 or later). From the project root:

```bash
javac -d out src/*.java
java -cp out Main
```

Run it from the project root, because the bot loads its answers from `data/knowledge-base.txt` using a relative path. You can also point it at a different file:

```bash
java -cp out Main path/to/another-knowledge-base.txt
```

Type `exit` or `quit` to end the conversation.

## How it works

The bot doesn't use machine learning. It matches keywords, and it works like this:

1. When the program starts, it reads the knowledge base, a plain text file made up of **intents**. An intent is something the user might want to ask about, such as "Artists of Cubism". It has a list of keywords (tokens) and a few possible responses.
2. Each message the user types is **normalized**: lowercased, accents removed, and punctuation stripped. That way "Quem pintou?", "QUEM PINTOU" and "quem pintou" all look the same, and "Dalí" matches "dali".
3. For every intent, the bot counts how many of its tokens appear in the message. The intent with the most matches wins. If two intents tie, the one that appears first in the file wins.
4. The bot answers with one of that intent's responses, picked at random so the conversation doesn't feel too repetitive. If nothing matches at all, it gives a fallback message.

Since the movement name is a token in every intent about that movement, a question like *"who were the Baroque artists?"* scores higher on "Artists of the Baroque" (matching `who`, `artists` and `baroque`) than on "Artists of Cubism" (matching only `who` and `artists`).

## Project structure

```text
.
├── data/
│   └── knowledge-base.txt   # intents, keywords and responses
├── src/
│   ├── Main.java            # entry point and console loop
│   ├── Chatbot.java         # abstract base class: matching, file I/O
│   ├── ArtChatbot.java      # concrete bot about art movements
│   ├── Intent.java          # one topic: keywords + possible responses
│   └── Message.java         # user input, normalized and split into words
└── README.md
```

## Class design

```mermaid
classDiagram
    class Chatbot {
        <<abstract>>
        -String name
        -Intent[] intents
        -int intentCount
        +addIntent(Intent) int
        +respond(String) String
        +respond(Message) String
        +findBestIntent(Message) int
        +loadFromFile(String) int
        +saveToFile(String) int
        +getIntroduction()* String
        +getFallbackResponse()* String
    }
    class ArtChatbot {
        +KNOWLEDGE_BASE_FILE
        +getIntroduction() String
        +getFallbackResponse() String
    }
    class Intent {
        -String name
        -String[] tokens
        -String[] responses
        +addToken(String) int
        +addResponse(String) int
        +countMatches(Message) int
        +pickResponse(Random) String
    }
    class Message {
        -String text
        -String[] words
        +normalize(String)$ String
        +contains(String) boolean
    }

    Chatbot <|-- ArtChatbot
    Chatbot "1" o-- "*" Intent
    Intent ..> Message : uses
    Chatbot ..> Message : uses
```


## Knowledge base format

Everything the bot knows lives in [`data/knowledge-base.txt`](data/knowledge-base.txt), so you can add or change content without touching the code:

```text
INTENT;Artists of Cubism
TOKENS;artist,artists,painter,painters,who,painted,cubism,cubist,cubists
RESPONSE;Cubism was created by Pablo Picasso and Georges Braque. Other important names are Juan Gris and Fernand Léger.
RESPONSE;Pablo Picasso and Georges Braque are the founders. Juan Gris, Fernand Léger and Robert Delaunay also stood out.
```

- `INTENT;` starts a new intent.
- `TOKENS;` lists its keywords, separated by commas.
- `RESPONSE;` adds one possible answer. An intent can have several.
- Blank lines and lines starting with `#` are ignored.

If the file has a malformed line, loading fails and the program tells you which file it couldn't read, instead of starting with half the data.

## Ideas for improvement

- Swap the fixed-size arrays for `ArrayList` so there's no hard limit on intents, tokens or responses.
- Give each token a weight, so the movement name counts more than generic words like "who" or "when".
- Remember the last movement discussed, so follow-ups like "and who were the artists?" work.
- Add unit tests (JUnit) for the matching logic and the file parser.
