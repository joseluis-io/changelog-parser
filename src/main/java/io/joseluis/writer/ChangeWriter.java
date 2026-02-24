package io.joseluis.writer;

import io.joseluis.model.ChangeEntry;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface ChangeWriter {

    void write(List<ChangeEntry> entries, Path outputPath) throws IOException;
    String writeToString(List<ChangeEntry> entries);
}