package io.joseluis;

import io.joseluis.model.ChangeEntry;
import io.joseluis.parser.ChangeParser;
import io.joseluis.parser.RegexChangeParser;
import io.joseluis.writer.ChangeWriter;
import io.joseluis.writer.TextChangeWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class App {

    private static final String DEFAULT_INPUT = "changelog.txt";
    private static final String DEFAULT_OUTPUT = "output.txt";

    public static void main(String[] args) {
        Path inputPath;
        Path outputPath;

        if (args.length == 2) {
            inputPath = Path.of(args[0]);
            outputPath = Path.of(args[1]);
        } else if (args.length == 0) {
            System.out.println("No arguments established. Using default paths...");
            inputPath = Path.of(DEFAULT_INPUT);
            outputPath = Path.of(DEFAULT_OUTPUT);
        } else {
            System.err.println("Error: you must set 0 or 2 arguments");
            System.exit(1);
            return;
        }

        if (!Files.exists(inputPath)) {
            System.err.println("Error: file not found at: " + inputPath.toAbsolutePath());
            System.err.println("Make sure 'input.txt' is in the root project or a valid path in argument");
            System.exit(1);
        }

        ChangeParser parser = new RegexChangeParser();
        ChangeWriter writer = new TextChangeWriter();

        try {
            System.out.println("Parsing file: " + inputPath.toAbsolutePath());
            List<ChangeEntry> entries = parser.parse(inputPath);
            System.out.println("Process  " + entries.size() + " entries.");

            System.out.println("Saving in: " + outputPath.toAbsolutePath());
            writer.write(entries, outputPath);
            System.out.println("Successful process");

        } catch (IOException e) {
            System.err.println("Error: I/O " + e.getMessage());
            System.exit(2);
        }
    }
}