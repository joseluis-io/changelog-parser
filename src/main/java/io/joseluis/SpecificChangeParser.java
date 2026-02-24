package io.joseluis;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class SpecificChangeParser implements ChangeParser {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("M/d/yyyy");

    // REGEX ACTUALIZADAS: Ahora todas terminan en (.*) para capturar texto en la misma línea
    private static final Pattern HEADER_PATTERN = Pattern.compile("^(\\d{1,2}/\\d{1,2}/\\d{4}),\\s*(.*)$");
    private static final Pattern SUMMARY_PATTERN = Pattern.compile("^\\*\\)\\s*(.*)$");
    private static final Pattern DESCRIPTION_PATTERN = Pattern.compile("(?i)^Description:\\s*(.*)$");
    private static final Pattern PURPOSE_PATTERN = Pattern.compile("(?i)^Purpose:\\s*(.*)$");
    private static final Pattern CHANGED_FILES_PATTERN = Pattern.compile("(?i)^Changed Files:\\s*(.*)$");
    private static final Pattern ADDED_FILES_PATTERN = Pattern.compile("(?i)^Added Files:\\s*(.*)$");
    private static final Pattern COMMENTS_PATTERN = Pattern.compile("(?i)^Comments:\\s*(.*)$");

    // Modos de nuestra máquina de estados
    private enum ActiveField {
        NONE, SUMMARY, CHANGED_FILES, ADDED_FILES, DESCRIPTION, PURPOSE, COMMENTS
    }

    // El contexto que viaja de línea en línea
    private static class StateContext {
        LocalDate currentDate;
        String currentAuthor;
        ChangeEntry.Builder currentBuilder;
        ActiveField activeField = ActiveField.NONE;
    }

    @Override
    public List<ChangeEntry> parse(Path path) throws IOException {
        try (Stream<String> lines = Files.lines(path, StandardCharsets.UTF_8)) {
            return processLines(lines);
        }
    }

    @Override
    public List<ChangeEntry> parseContent(String content) {
        if (content == null || content.isBlank()) return Collections.emptyList();
        return processLines(content.lines());
    }

    private List<ChangeEntry> processLines(Stream<String> lines) {
        List<ChangeEntry> result = new ArrayList<>();
        StateContext context = new StateContext();

        lines.forEach(line -> {
            String trimmedLine = line.trim();
            if (trimmedLine.isEmpty()) return;

            Matcher m;

            // 1. Cabecera (Fecha y Autor)
            if ((m = HEADER_PATTERN.matcher(trimmedLine)).matches()) {
                context.currentDate = LocalDate.parse(m.group(1), DATE_FORMATTER);
                context.currentAuthor = m.group(2);
                context.activeField = ActiveField.NONE;
                return;
            }

            // 2. Nuevo Cambio (Summary)
            if ((m = SUMMARY_PATTERN.matcher(trimmedLine)).matches()) {
                if (context.currentBuilder != null) {
                    result.add(context.currentBuilder.build()); // Guardamos el anterior
                }
                context.currentBuilder = new ChangeEntry.Builder()
                        .date(context.currentDate)
                        .author(context.currentAuthor)
                        .summary(m.group(1).trim()); // Añadimos el texto de la misma línea

                // ¡CRÍTICO! Entramos en modo SUMMARY para capturar líneas huérfanas
                context.activeField = ActiveField.SUMMARY;
                return;
            }

            // Si hay basura antes del primer cambio, la ignoramos
            if (context.currentBuilder == null) return;

            // 3. Procesar resto de etiquetas o líneas de continuación
            parseFields(trimmedLine, context);
        });

        // Guardar el último objeto al terminar el fichero
        if (context.currentBuilder != null) {
            result.add(context.currentBuilder.build());
        }

        return result;
    }

    private void parseFields(String line, StateContext context) {
        Matcher m;
        ChangeEntry.Builder builder = context.currentBuilder;

        if ((m = DESCRIPTION_PATTERN.matcher(line)).matches()) {
            context.activeField = ActiveField.DESCRIPTION;
            addIfNotEmpty(m.group(1), builder::addDescription);

        } else if ((m = PURPOSE_PATTERN.matcher(line)).matches()) {
            context.activeField = ActiveField.PURPOSE;
            addIfNotEmpty(m.group(1), builder::appendToPurpose);

        } else if ((m = CHANGED_FILES_PATTERN.matcher(line)).matches()) {
            context.activeField = ActiveField.CHANGED_FILES;
            addIfNotEmpty(m.group(1), builder::appendToChangedFiles);

        } else if ((m = ADDED_FILES_PATTERN.matcher(line)).matches()) {
            context.activeField = ActiveField.ADDED_FILES;
            addIfNotEmpty(m.group(1), builder::appendToAddedFiles);

        } else if ((m = COMMENTS_PATTERN.matcher(line)).matches()) {
            context.activeField = ActiveField.COMMENTS;
            // Si tienes un campo de comments en tu builder, úsalo. Si no, podrías meterlo en la descripción.
            addIfNotEmpty(m.group(1), builder::addDescription);

        } else {
            // LÍNEA DE CONTINUACIÓN MULTILÍNEA
            String trimmed = line.trim();
            boolean isNewBullet = trimmed.startsWith("-");

            // Limpiamos el guion si lo tiene
            String cleanLine = isNewBullet ? trimmed.substring(1).trim() : trimmed;
            if (cleanLine.isEmpty()) return;

            switch (context.activeField) {
                case SUMMARY -> builder.appendToSummary(cleanLine);
                case PURPOSE -> builder.appendToPurpose(cleanLine);
                case CHANGED_FILES -> builder.appendToChangedFiles(cleanLine);
                case ADDED_FILES -> builder.appendToAddedFiles(cleanLine);
                case DESCRIPTION, COMMENTS -> {
                    // Si es un nuevo guion (-) o la lista está vacía, añadimos un nuevo elemento.
                    // Si no, lo concatenamos a la última descripción que estábamos leyendo.
                    if (isNewBullet || context.currentBuilder.getDescriptions().isEmpty()) {
                        builder.addDescription(cleanLine);
                    } else {
                        builder.appendToLastDescription(cleanLine);
                    }
                }
                case NONE -> builder.addDescription(cleanLine);
            }
        }
    }

    // Mtodo auxiliar para no ensuciar el código con if(!isEmpty)
    private void addIfNotEmpty(String content, java.util.function.Consumer<String> consumer) {
        String cleanContent = content.trim();
        if (!cleanContent.isEmpty()) {
            consumer.accept(cleanContent);
        }
    }
}
