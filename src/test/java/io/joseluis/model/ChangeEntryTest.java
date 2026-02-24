package io.joseluis.model;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class ChangeEntryTest {

    @Test
    void builderShouldGenerateUuidIfNoneProvided() {
        ChangeEntry entry = new ChangeEntry.Builder().build();
        assertThat(entry.getUuid()).isNotNull();
    }

    @Test
    void builderShouldAppendToLastDescription() {
        ChangeEntry entry = new ChangeEntry.Builder()
                .addDescription("First line.")
                .appendToLastDescription("Segunda linea.")
                .build();

        assertThat(entry.getDescriptions()).hasSize(1);
        assertThat(entry.getDescriptions().get(0)).isEqualTo("First line. Segunda linea.");
    }
}