package ch.qos.logback.core.joran.event.stax;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import javax.xml.stream.Location;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BodyEvent_append_2_Test {

    /**
     * Instance of the class under test.
     */
    private BodyEvent bodyEvent;

    /**
     * Mocked {@link Location} required by the {@link BodyEvent} constructor.
     */
    @Mock
    private Location mockLocation;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a BodyEvent with an empty text so that the behaviour of
        // the append method can be observed without the side‑effect of a
        // leading "null" string.
        bodyEvent = new BodyEvent("", mockLocation);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the test tidy.
        bodyEvent = null;
    }

    @Test
    void append_singleString_appendsCorrectly() {
        // given
        String toAppend = "hello";
        // when
        bodyEvent.append(toAppend);
        // then
        assertEquals("hello", bodyEvent.getText(), "append should concatenate the provided string to the existing text");
    }

    @Test
    void append_multipleCalls_concatenatesInOrder() {
        // given
        String first = "hello";
        String second = "world";
        // when
        bodyEvent.append(first);
        bodyEvent.append(second);
        // then
        assertEquals("helloworld", bodyEvent.getText(), "multiple append calls should concatenate strings in the order they were invoked");
    }

    @Test
    void append_nullArgument_resultsInLiteralNullString() {
        // given
        // start with empty text (already done in setup)
        // when
        bodyEvent.append(null);
        // then
        assertEquals("null", bodyEvent.getText(), "Appending a null reference should result in the literal string \"null\"");
    }

    /**
     * Parameterised test that checks a variety of edge‑case inputs.
     *
     * <p>The expected result is simply the concatenation of the initial empty
     * text with the supplied argument, respecting Java's {@code +} operator
     * semantics (i.e. {@code null} becomes the literal {@code "null"}).
     */
    @ParameterizedTest(name = "append({0}) => \"{1}\"")
    @CsvSource({ // normal strings
    "'abc',          'abc'", // empty string
    "'',             ''", // whitespace only
    "'   ',          '   '", // Unicode / special characters
    "'µñïçø∂é',      'µñïçø∂é'", // escaped newline & tab (treated as two chars)
    "'\\n\\t',       '\\n\\t'", // very long string (repeated pattern)
    "'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa'," + "'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa'", // null argument (CsvSource cannot represent null directly, so we use a placeholder)
    "'<NULL>',       'null'" })
    void append_variousInputs_producesExpectedResult(String input, String expected) {
        // Convert placeholder <NULL> to actual null reference
        String toAppend = "<NULL>".equals(input) ? null : input;
        // when
        bodyEvent.append(toAppend);
        // then
        assertEquals(expected, bodyEvent.getText(), () -> "Appending " + (toAppend == null ? "null" : "'" + toAppend + "'") + " should result in \"" + expected + "\"");
    }
}