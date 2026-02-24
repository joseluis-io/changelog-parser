package io.joseluis.model;

import java.time.LocalDate;
import java.util.*;

public class ChangeEntry{
    private final UUID uuid;
    private final LocalDate date;
    private final String author;
    private final String summary;
    private final List<String> descriptions;
    private final String purpose;
    private final String changedFiles;
    private final String addedFiles;

    private ChangeEntry(Builder builder) {
        this.uuid = builder.uuid != null ? builder.uuid : UUID.randomUUID();
        this.date = builder.date;
        this.author = builder.author;
        this.summary = builder.summary;
        this.descriptions = Collections.unmodifiableList(new ArrayList<>(builder.descriptions));
        this.purpose = builder.purpose;
        this.changedFiles = builder.changedFiles;
        this.addedFiles = builder.addedFiles;
    }

    public UUID getUuid() {
        return uuid;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getAuthor() {
        return author;
    }

    public String getSummary() {
        return summary;
    }

    public List<String> getDescriptions() {
        return descriptions;
    }

    public String getPurpose() {
        return purpose;
    }

    public String getChangedFiles() {
        return changedFiles;
    }

    public String getAddedFiles() {
        return addedFiles;
    }

    public static class Builder {
        private UUID uuid;
        private LocalDate date;
        private String author;
        private String summary;
        private List<String> descriptions = new ArrayList<>();
        private String purpose;
        private String changedFiles;
        private String addedFiles;

        public Builder uuid(UUID uuid) {
            this.uuid = uuid;
            return this;
        }

        public Builder date(LocalDate date) {
            this.date = date;
            return this;
        }

        public Builder author(String author) {
            this.author = author;
            return this;
        }

        public Builder summary(String summary) {
            this.summary = summary;
            return this;
        }

        public Builder addDescription(String line) {
            this.descriptions.add(line);
            return this;
        }

        public Builder purpose(String purpose) {
            this.purpose = purpose;
            return this;
        }

        public Builder changedFiles(String changedFiles) {
            this.changedFiles = changedFiles;
            return this;
        }

        public Builder addedFiles(String addedFiles) {
            this.addedFiles = addedFiles;
            return this;
        }

        public Builder appendToSummary(String text) {
            this.summary = (this.summary == null || this.summary.isEmpty()) ? text : this.summary + " " + text;
            return this;
        }

        public Builder appendToPurpose(String text) {
            this.purpose = (this.purpose == null || this.purpose.isEmpty()) ? text : this.purpose + " " + text;
            return this;
        }

        public Builder appendToChangedFiles(String text) {
            // Los unimos con coma si hay múltiples ficheros en varias líneas
            this.changedFiles = (this.changedFiles == null || this.changedFiles.isEmpty()) ? text : this.changedFiles + ", " + text;
            return this;
        }

        public Builder appendToAddedFiles(String text) {
            this.addedFiles = (this.addedFiles == null || this.addedFiles.isEmpty()) ? text : this.addedFiles + ", " + text;
            return this;
        }

        public List<String> getDescriptions() {
            return this.descriptions;
        }

        public Builder appendToLastDescription(String text) {
            if (!this.descriptions.isEmpty()) {
                int lastIndex = this.descriptions.size() - 1;
                String currentText = this.descriptions.get(lastIndex);
                this.descriptions.set(lastIndex, currentText + " " + text);
            }
            return this;
        }

        public ChangeEntry build() {
            return new ChangeEntry(this);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ChangeEntry that = (ChangeEntry) o;
        return Objects.equals(uuid, that.uuid) && Objects.equals(date, that.date) && Objects.equals(author, that.author) && Objects.equals(summary, that.summary) && Objects.equals(descriptions, that.descriptions) && Objects.equals(purpose, that.purpose) && Objects.equals(changedFiles, that.changedFiles) && Objects.equals(addedFiles, that.addedFiles);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid, date, author, summary, descriptions, purpose, changedFiles, addedFiles);
    }
}
