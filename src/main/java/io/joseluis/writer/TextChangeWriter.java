package io.joseluis.writer;

import io.joseluis.model.ChangeEntry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class TextChangeWriter implements ChangeWriter {

    private static final DateTimeFormatter OUTPUT_DATE_FORMATTER = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final String SEPARATOR = "|";

    @Override
    public void write(List<ChangeEntry> entries, Path outputPath) throws IOException {
        String content = writeToString(entries);
        Files.writeString(outputPath, content, StandardCharsets.UTF_8);
    }

    @Override
    public String writeToString(List<ChangeEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();

        sb.append("Change ID|Changed Date|Changed By|Summary|Description|Purpose|Changed Files|Added Files\n");

        for (ChangeEntry entry : entries) {
            sb.append(entry.getUuid().toString()).append(SEPARATOR)
                    .append(entry.getDate().format(OUTPUT_DATE_FORMATTER)).append(SEPARATOR)
                    .append(clean(entry.getAuthor())).append(SEPARATOR)
                    .append(clean(entry.getSummary())).append(SEPARATOR)
                    .append(formatDescriptions(entry.getDescriptions())).append(SEPARATOR)
                    .append(clean(entry.getPurpose())).append(SEPARATOR)
                    .append(clean(entry.getChangedFiles())).append(SEPARATOR)
                    .append(clean(entry.getAddedFiles()))
                    .append("\n"); // Salto de línea al final de cada registro
        }

        return sb.toString();
    }

    /**
     * Método defensivo: Evita nulos y elimina posibles pipes (|) o saltos de línea
     * dentro del texto para no romper la estructura de la tabla.
     */
    private String clean(String text) {
        if (text == null) return "";
        return text.replace("|", " ")
                .replace("\n", " ")
                .replace("\r", "");
    }

    /**
     * Formatea la lista de descripciones en una sola línea,
     * separando las cláusulas con el guion exigido por el enunciado.
     */
    private String formatDescriptions(List<String> descriptions) {
        if (descriptions == null || descriptions.isEmpty()) return "";

        return descriptions.stream()
                .map(desc -> "- " + clean(desc))
                .collect(Collectors.joining(" "));
    }
}