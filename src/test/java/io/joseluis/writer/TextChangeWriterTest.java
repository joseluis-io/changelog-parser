package io.joseluis.writer;

import io.joseluis.model.ChangeEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TextChangeWriterTest {

    private ChangeWriter writer;

    private final UUID fixedId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private final String HEADER = "Change ID|Changed Date|Changed By|Summary|Description|Purpose|Changed Files|Added Files";

    @BeforeEach
    void setUp() {
        writer = new TextChangeWriter();
    }

    @Test
    void shouldReturnEmptyStringForEmptyList() {
        String result = writer.writeToString(Collections.emptyList());
        assertThat(result).isEmpty();

        String nullResult = writer.writeToString(null);
        assertThat(nullResult).isEmpty();
    }

    @Test
    void shouldFormatCompleteEntryCorrectly() {
        ChangeEntry entry = new ChangeEntry.Builder()
                .uuid(fixedId)
                .date(LocalDate.of(2005, 1, 6))
                .author("Simon")
                .summary("Changed data structure")
                .addDescription("First clause")
                .purpose("Improve performance")
                .changedFiles("SystemConfig.cpp")
                .addedFiles("NewFile.cpp")
                .build();

        String result = writer.writeToString(List.of(entry));
        String[] lines = result.split("\n");

        assertThat(lines).hasSize(2);
        assertThat(lines[0]).isEqualTo(HEADER);

        String expectedRow = "123e4567-e89b-12d3-a456-426614174000|01/06/2005|Simon|Changed data structure|- First clause|Improve performance|SystemConfig.cpp|NewFile.cpp";
        assertThat(lines[1]).isEqualTo(expectedRow);
    }

    @Test
    void shouldHandleMissingOptionalFieldsWithEmptyPipes() {
        ChangeEntry entry = new ChangeEntry.Builder()
                .uuid(fixedId)
                .date(LocalDate.of(2004, 11, 23))
                .author("Johnason")
                .summary("Minor fix")
                .build();

        String result = writer.writeToString(List.of(entry));
        String[] lines = result.split("\n");

        String expectedRow = "123e4567-e89b-12d3-a456-426614174000|11/23/2004|Johnason|Minor fix||||";
        assertThat(lines[1]).isEqualTo(expectedRow);
    }

    @Test
    void shouldFlattenMultipleDescriptionsIntoOneLine() {
        ChangeEntry entry = new ChangeEntry.Builder()
                .uuid(fixedId)
                .date(LocalDate.of(2004, 12, 1))
                .author("Eric")
                .summary("Multi desc")
                .addDescription("First point.")
                .addDescription("Second point.")
                .build();

        String result = writer.writeToString(List.of(entry));
        String[] lines = result.split("\n");

        String expectedRow = "123e4567-e89b-12d3-a456-426614174000|12/01/2004|Eric|Multi desc|- First point. - Second point.|||";
        assertThat(lines[1]).isEqualTo(expectedRow);
    }

    @Test
    void shouldCleanPipesAndNewlinesToPreventCorruptingTheTable() {
        ChangeEntry entry = new ChangeEntry.Builder()
                .uuid(fixedId)
                .date(LocalDate.of(2004, 12, 2))
                .author("Johnason")
                // Inject pipes and newlines
                .summary("Fix | bug \n now")
                .addDescription("Line 1\r\nLine 2")
                .build();

        String result = writer.writeToString(List.of(entry));
        String[] lines = result.split("\n");

        // pipes and newlines should be spaces
        String expectedRow = "123e4567-e89b-12d3-a456-426614174000|12/02/2004|Johnason|Fix   bug   now|- Line 1 Line 2|||";
        assertThat(lines[1]).isEqualTo(expectedRow);
    }

    @Test
    void shouldWriteDataToFileSystem(@TempDir Path tempDir) throws IOException {
        Path outputFile = tempDir.resolve("output_test.txt");

        ChangeEntry entry = new ChangeEntry.Builder()
                .uuid(fixedId)
                .date(LocalDate.of(2005, 1, 10))
                .author("Simon")
                .summary("Testing file I/O")
                .build();

        writer.write(List.of(entry), outputFile);

        assertThat(Files.exists(outputFile)).isTrue();

        List<String> fileLines = Files.readAllLines(outputFile);
        assertThat(fileLines).hasSize(2);
        assertThat(fileLines.get(0)).isEqualTo(HEADER);
        assertThat(fileLines.get(1)).startsWith("123e4567");
        String expectedRow = "123e4567-e89b-12d3-a456-426614174000|01/10/2005|Simon|Testing file I/O||||";
        assertThat(fileLines.get(1)).isEqualTo(expectedRow);
    }
}