package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.List;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NamedComponentModel_setName_Test {

    private NamedComponentModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        model = new NamedComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up per‑test resources if needed.
        model = null;
    }

    private static Stream<Arguments> provideAssignsProvidedValueCases() {
        return Stream.of(// normal non‑empty string
        Arguments.of(List.of("ComponentA"), "ComponentA"), // empty string
        Arguments.of(List.of(""), ""), // null value
        Arguments.of(List.of((String) null), null), // two successive calls with different values – second overwrites first
        Arguments.of(List.of("First", "Second"), "Second"));
    }

    private static Stream<Arguments> provideRepeatedSameValueCases() {
        return Stream.of(// three identical calls
        Arguments.of("Repeated", 3));
    }

    @Test
    void setName_assignsGivenValue() {
        // given
        String expectedName = "myComponent";
        // when
        model.setName(expectedName);
        // then
        assertEquals(expectedName, model.getName(), "The name set via setName should be returned by getName");
    }

    @Test
    void setName_allowsNullValue() {
        // given
        String expectedName = null;
        // when
        model.setName(expectedName);
        // then
        assertNull(model.getName(), "The name should be null after setting a null value");
    }

    /**
     * Verifies that {@code setName} stores the supplied value correctly.
     *
     * <p>The test data includes:
     * <ul>
     *   <li>a regular non‑empty string</li>
     *   <li>an empty string</li>
     *   <li>a {@code null} value</li>
     *   <li>two successive calls with different values (the second must win)</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "{index} ⇒ inputs={0}, expected={1}")
    @MethodSource("provideAssignsProvidedValueCases")
    void setName_assignsProvidedValue(List<String> inputs, String expected) {
        // Apply each input in order – this also covers the “call twice” case.
        for (String name : inputs) {
            model.setName(name);
        }
        // Verify the final state via the public getter.
        assertEquals(expected, model.getName(), "The name after setName calls should match the expected value");
    }

    @Test
    void setName_withVeryLongString() {
        // given – a string consisting of 10 000 'a' characters
        String veryLong = "a".repeat(10_000);
        // when
        model.setName(veryLong);
        // then
        assertEquals(veryLong, model.getName(), "The very long string should be stored without truncation");
        assertEquals(10_000, model.getName().length(), "The stored string length must be exactly 10 000");
    }

    @Test
    void setName_withWhitespaceOnlyString() {
        // given – a string containing spaces, tabs and newlines only
        String whitespace = "   \t\n   ";
        // when
        model.setName(whitespace);
        // then
        assertEquals(whitespace, model.getName(), "Whitespace‑only strings must be preserved exactly");
    }

    @Test
    void setName_withSpecialCharacters() {
        // given – a string with a variety of punctuation and symbols
        String specials = "!@#$%^&*()_+-=[]{}|;':,.<>/?`~";
        // when
        model.setName(specials);
        // then
        assertEquals(specials, model.getName(), "All special characters should be stored unchanged");
    }

    @Test
    void setName_withUnicodeCharacters() {
        // given – Japanese characters and an earth‑globe emoji
        String unicode = "こんにちは世界🌏";
        // when
        model.setName(unicode);
        // then
        assertEquals(unicode, model.getName(), "Unicode characters must be handled correctly");
    }

    @ParameterizedTest(name = "{index} ⇒ repeated value=''{0}'' {1} times")
    @MethodSource("provideRepeatedSameValueCases")
    void setName_repeatedSameValue(String value, int repetitions) {
        // Apply the same value repeatedly
        for (int i = 0; i < repetitions; i++) {
            model.setName(value);
        }
        // Final value must equal the supplied one
        assertEquals(value, model.getName(), "After repeated identical setName calls the stored value must stay unchanged");
    }

    @Test
    void setName_withNewlineCharacters() {
        // given – a string containing LF and CRLF sequences
        String multiline = "Line1\nLine2\r\nLine3";
        // when
        model.setName(multiline);
        // then
        assertEquals(multiline, model.getName(), "Newline and carriage‑return characters must be preserved");
    }
}