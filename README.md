# Changelog Parser & Exporter

## 🚀 Getting Started

### Prerequisites
* Java 17 or higher (i did use jdk 25)
* Maven 3.6+
* Developed in Intellij Idea (maven project)

### Execution
The application features a hybrid CLI approach. You can provide the input and output file paths as arguments, or simply run it without arguments to use the default fallback files (`input.txt` and `output.txt` in the root directory) for a plug-and-play developer experience.

```bash
# 1. Compile the project and run tests
mvn clean package

# 2. Run with default files (Fallback mode - Recommended for quick testing)
java -jar target/ChangelogProcessor-1.0-SNAPSHOT.jar

# OR Run with specific file paths
java -jar target/ChangelogProcessor-1.0-SNAPSHOT.jar path/to/your/input.txt path/to/output.txt
```

# Architecture & Design Decisions
The application is structured into domain-driven packages (model, parser, writer) and relies on interfaces (ChangeParser, ChangeWriter) to decouple the I/O logic from the core domain.

1. Why Plain Java and No Spring Framework?
   For a standalone CLI tool whose sole purpose is text processing would be overkill to use Spring. Spring is fantastic for web applications and complex microservices, but here it would add unnecessary startup time, memory overhead, and bloated dependencies.
   Instead, I opted for Plain Java with manual Dependency Injection. This keeps the execution lightning-fast, the artifact size minimal, and the codebase strictly focused on the domain logic.

2. State Machine + Regex for Parsing (RegexChangeParser)
   Human-written logs are inherently unpredictable (extra spaces, inconsistent capitalization, inline vs. multiline descriptions).

   - Why Regex over String manipulation (substring/indexOf)? String manipulation is fragile and prone to IndexOutOfBoundsException. Regex allows for tolerant pattern matching.

   - The State Machine: To handle multiline elements (like - bullet points spanning multiple lines), the parser uses a Context/State machine. It reads line by line, remembers the activeField, and routes the text accordingly. This avoids loading the entire file into memory as a single string, making it highly memory-efficient.

3. Immutability & Builder Pattern (ChangeEntry)

   The domain model ChangeEntry is strictly immutable. To handle the complex, line-by-line construction of this object (especially concatenating multiline descriptions), I implemented the Builder Pattern. It encapsulates the logic for joining strings and generating UUIDs, ensuring that once a ChangeEntry is built, its state cannot be corrupted.

4. Two-Step Date Validation

   Instead of writing a massive, unreadable Regex to validate leap years and month lengths, I used a two-step approach:

   - Syntactic Filter (Regex): ^(\\d{1,2}/\\d{1,2}/\\d{4}) quickly discards lines that aren't headers.

   - Semantic Validation: LocalDate.parse() delegates the complex calendar logic to the standard Java API, ensuring bad dates fail gracefully.

5. Defensive Writing (PipeSeparatedChangeWriter)

   To prevent table corruption, the writer actively sanitizes the input. If a human accidentally typed a pipe (|) or a newline inside a summary, the writer cleans it before appending it to the output, ensuring the CSV/Pipe format remains structurally intact.

# Version Control (Local Git Repository)
I have included the .git folder in this submission. It tells the story of how the application was built iteratively: from setting up the domain model, applying TDD for the regex parser, to wiring the CLI entry point.

# Testing Strategy
The project was developed with a strong focus on testing (using JUnit 5 and AssertJ), covering both the "Happy Path" and severe edge cases:

- Orphan Lines: Text without labels defaults to the last active field.
- Inline Descriptions: Handling cases where the text starts on the same line as the label.
- I/O Testing: Used JUnit's @TempDir to test actual file system writing without polluting the repository or causing permission issues.

# AI Usage Transparency
In the spirit of transparency, I utilized AI (Gemini chatbot) during this assessment as a validator and pair programming partner.

While I owned the overarching architecture, the separation of concerns, and the core algorithm design (choosing a State Machine over bulk string reading, prioritizing KISS over Spring), I used AI to:

- Validate edge cases I might have missed.
- Refine complex Regular Expressions to ensure they were robust against whitespace anomalies.
- Accelerate boilerplate generation for test datasets.

This approach allowed me to focus on the higher-level engineering problem-designing rather than getting slowed down in regex syntax debugging.