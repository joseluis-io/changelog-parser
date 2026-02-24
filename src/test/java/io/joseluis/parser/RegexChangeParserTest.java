package io.joseluis.parser;

import io.joseluis.model.ChangeEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RegexChangeParserTest {

    private ChangeParser parser;

    @BeforeEach
    void setUp(){
        parser = new RegexChangeParser();
    }

    @Test
    void shouldParseBasicChangelog(){
        String input = """
                11/12/2004, Simon
                 *) Added this file.
                """;
        List<ChangeEntry> result = parser.parseContent(input);
        ChangeEntry expectedEntry = new ChangeEntry.Builder()
                .date(LocalDate.of(2004, 11, 12))
                .author("Simon")
                .summary("Added this file.")
                .build();
        assertThat(result.get(0))
                .usingRecursiveComparison()
                .ignoringFields("uuid")
                .isEqualTo(expectedEntry);
    }

    @Test
    void shouldParseSeveralSummaries(){
        String input = """
                11/23/2004, Johnason
                 *) Florida payment interface
                 Changed files: SystemConfig.cpp/h
                 Description:
                 - It map FirstName, LastName, MidName, SufName before. Now it only map
                 the Name field.
                 *) Flat App Version
                 Changed files: SystemConfig.cpp/h
                 Description:
                 - Read nFlatAppVersion in Cls_cls.cfg
                """;
        List<ChangeEntry> result = parser.parseContent(input);
        ChangeEntry firstExpectedEntry = new ChangeEntry.Builder()
                .date(LocalDate.of(2004, 11, 23))
                .author("Johnason")
                .summary("Florida payment interface")
                .changedFiles("SystemConfig.cpp/h")
                .addDescription("It map FirstName, LastName, MidName, SufName before. Now it only map the Name field.")
                .build();
        assertThat(result.get(0))
                .usingRecursiveComparison()
                .ignoringFields("uuid")
                .isEqualTo(firstExpectedEntry);
        ChangeEntry secondExpectedEntry = new ChangeEntry.Builder()
                .date(LocalDate.of(2004, 11, 23))
                .author("Johnason")
                .summary("Flat App Version")
                .changedFiles("SystemConfig.cpp/h")
                .addDescription("Read nFlatAppVersion in Cls_cls.cfg")
                .build();
        assertThat(result.get(1))
                .usingRecursiveComparison()
                .ignoringFields("uuid")
                .isEqualTo(secondExpectedEntry);
    }

    @Test
    void shouldParseMultilineFileLists() {
        String input = """
                12/01/2004, Johnason
                 *) Add code to delete transactions
                 Changed files:
                 - SystemTrans.cpp
                 - SystemTransNew.cpp
                 - SystemTrans.h
                """;
        List<ChangeEntry> result = parser.parseContent(input);

        ChangeEntry expected = new ChangeEntry.Builder()
                .date(LocalDate.of(2004, 12, 1))
                .author("Johnason")
                .summary("Add code to delete transactions")
                .changedFiles("SystemTrans.cpp, SystemTransNew.cpp, SystemTrans.h")
                .build();

        assertThat(result.get(0))
                .usingRecursiveComparison()
                .ignoringFields("uuid")
                .isEqualTo(expected);
    }

    @Test
    void shouldParseInlineDescriptionAndPurpose() {
        String input = """
                12/13/2004, Johnason
                 *) Fix a logic problem in Filter
                 Purpose:
                 - Filter didn't work for the transactions.
                 Description: Enlarge CLSCfgMsg size to 39, and add the new message item.
                """;
        List<ChangeEntry> result = parser.parseContent(input);

        ChangeEntry expected = new ChangeEntry.Builder()
                .date(LocalDate.of(2004, 12, 13))
                .author("Johnason")
                .summary("Fix a logic problem in Filter")
                .purpose("Filter didn't work for the transactions.")
                .addDescription("Enlarge CLSCfgMsg size to 39, and add the new message item.")
                .build();

        assertThat(result.get(0))
                .usingRecursiveComparison()
                .ignoringFields("uuid")
                .isEqualTo(expected);
    }

    @Test
    void shouldHandleOrphanLinesAndComments() {
        String input = """
                12/09/2004, Eric
                 *) Added new CLEAN_WHEN_LOGOFF to cls_cls.cfg
                 This is to delete all completed transactions when log-off
                 Comments:
                 - Needs to be tested by QA.
                """;
        List<ChangeEntry> result = parser.parseContent(input);

        ChangeEntry expected = new ChangeEntry.Builder()
                .date(LocalDate.of(2004, 12, 9))
                .author("Eric")
                // TODO: Como "This is to..." no tenía etiqueta, se concatenó al summary activo
                .summary("Added new CLEAN_WHEN_LOGOFF to cls_cls.cfg This is to delete all completed transactions when log-off")
                .addDescription("Needs to be tested by QA.") // Comments se mapeó a Description
                .build();

        assertThat(result.get(0))
                .usingRecursiveComparison()
                .ignoringFields("uuid")
                .isEqualTo(expected);
    }

    @Test
    void shouldParseComplexMultilineEntry() {
        String input = """
                12/01/2004, Johnason
                 *) Add code to delete transactions from nist_ipa, nist_ipa_pm, nist_ipa_print,
                 nist_ipa_print_pm
                 Changed files:
                 - SystemTrans.cpp
                 - SystemTransNew.cpp
                 - SystemTrans.h
                 Description:
                 - Add one new function: CLSTransDeleteException
                 - Call this new function in CLSTransDeleteRec() and CLSTransNewDeleteRec()
                 - In this case, these four tables should not be put in INFO_TABLE. Before
                 we put them into it, which will cause a bug: When the transaction has
                 exception and has been scanned, the exception will be removed if user
                 views demo and saves it.
                """;

        List<ChangeEntry> result = parser.parseContent(input);

        ChangeEntry expected = new ChangeEntry.Builder()
                .date(LocalDate.of(2004, 12, 1))
                .author("Johnason")
                // El summary multilínea concatenado con un espacio
                .summary("Add code to delete transactions from nist_ipa, nist_ipa_pm, nist_ipa_print, nist_ipa_print_pm")
                // Los ficheros limpios de guiones y separados por comas
                .changedFiles("SystemTrans.cpp, SystemTransNew.cpp, SystemTrans.h")
                // Añadimos las descripciones una a una. La última es la gran concatenación de 4 líneas.
                .addDescription("Add one new function: CLSTransDeleteException")
                .addDescription("Call this new function in CLSTransDeleteRec() and CLSTransNewDeleteRec()")
                .addDescription("In this case, these four tables should not be put in INFO_TABLE. Before we put them into it, which will cause a bug: When the transaction has exception and has been scanned, the exception will be removed if user views demo and saves it.")
                .build();

        assertThat(result)
                .hasSize(1); // Nos aseguramos de que no ha creado dos registros por error

        assertThat(result.get(0))
                .usingRecursiveComparison()
                .ignoringFields("uuid")
                .isEqualTo(expected);
    }

    @Test
    void shouldHandleEmptyOrBlankInput() {
        String blankInput = "   \n  \n  ";
        List<ChangeEntry> result = parser.parseContent(blankInput);
        assertThat(result).isEmpty();

        List<ChangeEntry> nullResult = parser.parseContent(null);
        assertThat(nullResult).isEmpty();
    }

    @Test
    void shouldIgnoreGarbageTextBeforeFirstHeader() {
        String input = """
                Change History:
                =================================
                This is a legacy file. Do not edit.
                
                11/12/2004, Simon
                 *) Added this file.
                """;

        List<ChangeEntry> result = parser.parseContent(input);

        ChangeEntry expected = new ChangeEntry.Builder()
                .date(LocalDate.of(2004, 11, 12))
                .author("Simon")
                .summary("Added this file.")
                .build();

        assertThat(result).hasSize(1);
        assertThat(result.get(0))
                .usingRecursiveComparison()
                .ignoringFields("uuid")
                .isEqualTo(expected);
    }


}