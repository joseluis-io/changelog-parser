package io.joseluis.parser;

import io.joseluis.model.ChangeEntry;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface ChangeParser {
    List<ChangeEntry> parse(Path changelogPath) throws IOException;
    List<ChangeEntry> parseContent(String content);
}
