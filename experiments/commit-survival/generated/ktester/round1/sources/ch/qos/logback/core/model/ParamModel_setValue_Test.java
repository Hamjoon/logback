package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ParamModel_setValue_Test {

    private ParamModel paramModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        paramModel = new ParamModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        paramModel = null;
    }

    private static Stream<Arguments> basicAssignmentsProvider() {
        String longString = "a".repeat(1000);
        return Stream.of(// Assign a typical non‑empty string
        Arguments.of(new String[] { "example" }, "example", "Assign a typical non‑empty string and verify that getValue() returns the same value."), // Assign an empty string
        Arguments.of(new String[] { "" }, "", "Assign an empty string and verify that getValue() returns an empty string."), // Assign null
        Arguments.of(new String[] { null }, null, "Assign null and verify that getValue() returns null."), // Assign a very long string (1000 characters)
        Arguments.of(new String[] { longString }, longString, "Assign a very long string (1000 characters) and verify correct storage."), // Set the same value twice consecutively
        Arguments.of(new String[] { "duplicate", "duplicate" }, "duplicate", "Set the same value twice consecutively and verify that the final stored value remains unchanged."));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of(new String[] { "!@#$%^&*()_+" }, "!@#$%^&*()_+", "Assign a string containing a variety of punctuation characters and verify exact retrieval."));
    }

    private static Stream<Arguments> whitespaceProvider() {
        return Stream.of(Arguments.of(new String[] { "   " }, "   ", "Assign a string consisting only of spaces and ensure whitespace is preserved."));
    }

    private static Stream<Arguments> unicodeProvider() {
        return Stream.of(Arguments.of(new String[] { "こんにちは" }, "こんにちは", "Assign a string with non‑ASCII Unicode characters (Japanese greeting) and verify correct retrieval."));
    }

    private static Stream<Arguments> newlineProvider() {
        return Stream.of(Arguments.of(new String[] { "line1\nline2" }, "line1\nline2", "Assign a string containing a newline character and verify that the stored value retains the newline."));
    }

    private static Stream<Arguments> sequentialUpdatesProvider() {
        return Stream.of(Arguments.of(new String[] { "first", "second" }, "second", "Call setValue() twice with different strings; the second call should overwrite the first."));
    }

    @Test
    @DisplayName("setValue should store the provided string")
    void setValue_storesProvidedString() {
        // given
        String expected = "someValue";
        // when
        paramModel.setValue(expected);
        // then
        assertEquals(expected, paramModel.getValue(), "The value returned by getValue() should match the value passed to setValue()");
    }

    @Test
    @DisplayName("setValue should allow null values")
    void setValue_allowsNull() {
        // given
        String expected = null;
        // when
        paramModel.setValue(expected);
        // then
        assertNull(paramModel.getValue(), "The value should be null after setting a null value");
    }

    @Test
    @DisplayName("setValue should overwrite previous value")
    void setValue_overwritesPreviousValue() {
        // given
        paramModel.setValue("first");
        String expected = "second";
        // when
        paramModel.setValue(expected);
        // then
        assertEquals(expected, paramModel.getValue(), "The new value should replace the previous one");
    }

    /**
     * Basic assignments: typical, empty, null, long and duplicate values.
     */
    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("basicAssignmentsProvider")
    void setValue_basicAssignments(String[] inputs, String expected, String description) {
        // Apply each input sequentially (some cases have two calls)
        for (String v : inputs) {
            paramModel.setValue(v);
        }
        // Verify the final stored value
        if (expected == null) {
            assertNull(paramModel.getValue(), description);
        } else {
            assertEquals(expected, paramModel.getValue(), description);
        }
    }

    /**
     * Special characters handling.
     */
    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("specialCharactersProvider")
    void setValue_specialCharacters(String[] inputs, String expected, String description) {
        for (String v : inputs) {
            paramModel.setValue(v);
        }
        assertEquals(expected, paramModel.getValue(), description);
    }

    /**
     * Whitespace handling (preserve spaces).
     */
    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("whitespaceProvider")
    void setValue_whitespaceHandling(String[] inputs, String expected, String description) {
        for (String v : inputs) {
            paramModel.setValue(v);
        }
        assertEquals(expected, paramModel.getValue(), description);
    }

    /**
     * Unicode characters handling.
     */
    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("unicodeProvider")
    void setValue_unicodeCharacters(String[] inputs, String expected, String description) {
        for (String v : inputs) {
            paramModel.setValue(v);
        }
        assertEquals(expected, paramModel.getValue(), description);
    }

    /**
     * Newline handling.
     */
    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("newlineProvider")
    void setValue_newlineHandling(String[] inputs, String expected, String description) {
        for (String v : inputs) {
            paramModel.setValue(v);
        }
        assertEquals(expected, paramModel.getValue(), description);
    }

    /**
     * Multiple sequential updates: ensure the last call wins.
     */
    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("sequentialUpdatesProvider")
    void setValue_multipleSequentialUpdates(String[] inputs, String expected, String description) {
        for (String v : inputs) {
            paramModel.setValue(v);
        }
        assertEquals(expected, paramModel.getValue(), description);
    }
}
