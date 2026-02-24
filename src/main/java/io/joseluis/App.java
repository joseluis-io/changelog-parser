package io.joseluis;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class App {
    public static void main(String[] args) {
        checkArguments(args);

        String inputPath = args[0];
        Path filepath = Paths.get(inputPath);

        argumentIsFile(filepath);

        ChangeParser parser = new SpecificChangeParser();
        try {
            List<ChangeEntry> changes = parser.parse(filepath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void argumentIsFile(Path path) {
        if(!Files.exists(path)){
            System.err.println("Error: File does not exists");
            System.exit(1);
        }
    }

    private static void checkArguments(String[] args) {
        if(args.length == 0){
            System.err.println("Error: please indicate the path of the file.");
            System.out.println("Use: java -jar changelog-parser.jar <filepath>");
            System.exit(1);
        }
    }
}
