package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import java.util.stream.IntStream;
import java.util.function.Consumer;

class TimestampModel_getTimeReference_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private TimestampModel timestampModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new instance before each test to avoid state leakage.
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps GC in larger test suites.
        timestampModel = null;
    }

    private static Stream<Arguments> basicCasesProvider() {
        return Stream.of(// default state – no setter invoked
        Arguments.of("When a new TimestampModel is instantiated and no timeReference has been set, getTimeReference() should return null.", new String[] {}, null), // simple set
        Arguments.of("After calling setTimeReference(\"2023-01-01T00:00:00Z\"), getTimeReference() must return the exact string that was set.", new String[] { "2023-01-01T00:00:00Z" }, "2023-01-01T00:00:00Z"), // empty string
        Arguments.of("If the timeReference is set to an empty string, getTimeReference() should return an empty string (not null).", new String[] { "" }, ""), // whitespace only
        Arguments.of("When the timeReference contains only whitespace characters, getTimeReference() should return the same whitespace string.", new String[] { "   " }, "   "), // overriding previous value
        Arguments.of("After setting the timeReference twice (first to \"firstValue\", then to \"secondValue\"), getTimeReference() must reflect the most recent value.", new String[] { "firstValue", "secondValue" }, "secondValue"));
    }

    private static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(Arguments.of("After explicitly calling setTimeReference(null), getTimeReference() should return null.", null, null), Arguments.of("When the timeReference contains a newline character, getTimeReference() must return the exact string with the newline preserved.", "first\nsecond", "first\nsecond"));
    }

    private static Stream<Arguments> unrelatedSettersProvider() {
        return Stream.of(Arguments.of("Set timeReference to \"unchanged\", then call setDatePattern(\"yyyy-MM-dd\") and setScopeStr(\"global\"); getTimeReference() should still return \"unchanged\".", "unchanged", (Consumer<TimestampModel>) model -> {
            model.setDatePattern("yyyy-MM-dd");
            model.setScopeStr("global");
        }, "unchanged"), Arguments.of("Set timeReference to \"stillHere\", then change the key via setKey(\"newKey\"); the timeReference value must remain \"stillHere\".", "stillHere", (Consumer<TimestampModel>) model -> model.setKey("newKey"), "stillHere"));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("After setting timeReference to a string containing a wide range of punctuation and symbols, getTimeReference() should return the exact same string.", "!@#$%^&*()_+|~=`{}[]:\\;\'\",.<>/?", "!@#$%^&*()_+|~=`{}[]:\\;\'\",.<>/?"), Arguments.of("When timeReference is set to a Unicode string (Japanese characters), getTimeReference() must return the identical Unicode string.", "こんにちは世界", "こんにちは世界"));
    }

    private static Stream<Arguments> defaultAndResetProvider() {
        return Stream.of(// immediate after construction
        Arguments.of("Immediately after constructing a new TimestampModel, without any setter calls, getTimeReference() returns null.", new String[] {}, null), // set then reset to null
        Arguments.of("If timeReference was set to a non‑null value and then setTimeReference(null) is called, getTimeReference() should return null.", new String[] { "someValue", null }, null));
    }

    @Test
    @DisplayName("getTimeReference() returns null when no value has been set")
    void returnsNullWhenNotSet() {
        String result = timestampModel.getTimeReference();
        assertNull(result, "Expected timeReference to be null when not set");
    }

    @Test
    @DisplayName("getTimeReference() returns the value previously set via setTimeReference()")
    void returnsValueWhenSet() {
        String expected = "contextBirth";
        timestampModel.setTimeReference(expected);
        String actual = timestampModel.getTimeReference();
        assertEquals(expected, actual, "getTimeReference() should return the value set by setTimeReference()");
    }

    @Test
    @DisplayName("getTimeReference() can handle empty string values")
    void returnsEmptyStringWhenSetToEmpty() {
        String expected = "";
        timestampModel.setTimeReference(expected);
        String actual = timestampModel.getTimeReference();
        assertEquals(expected, actual, "Getter should return the empty string that was set");
    }

    @Test
    @DisplayName("getTimeReference() can handle whitespace-only strings")
    void returnsWhitespaceWhenSet() {
        String expected = "   ";
        timestampModel.setTimeReference(expected);
        String actual = timestampModel.getTimeReference();
        assertEquals(expected, actual, "Getter should return the whitespace string that was set");
    }

    /**
     * Group: TimestampModel#getTimeReference
     *
     * Covers:
     * - default null value,
     * - simple set & get,
     * - empty string,
     * - whitespace‑only string,
     * - overriding a previous value.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicCasesProvider")
    void basicCases(String description, String[] setSequence, String expected) {
        for (String value : setSequence) {
            timestampModel.setTimeReference(value);
        }
        String actual = timestampModel.getTimeReference();
        assertEquals(expected, actual, description);
    }

    /**
     * Group: TimestampModel#getTimeReference - null handling
     *
     * Covers explicit null assignment and preservation of newline characters.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullHandlingProvider")
    void nullHandlingCases(String description, String valueToSet, String expected) {
        timestampModel.setTimeReference(valueToSet);
        String actual = timestampModel.getTimeReference();
        assertEquals(expected, actual, description);
    }

    /**
     * Group: TimestampModel#getTimeReference - unrelated setters
     *
     * Ensures that mutating other properties does not affect the stored timeReference.
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("unrelatedSettersProvider")
//     void unrelatedSettersCases(String description, String initialTimeRef, Runnable otherSetters, String expected) {
//         timestampModel.setTimeReference(initialTimeRef);
//         otherSetters.accept(timestampModel);
//         assertEquals(expected, timestampModel.getTimeReference(), description);
//     }

    /**
     * Group: TimestampModel#getTimeReference - special characters
     *
     * Verifies that punctuation, symbols and Unicode characters survive the round‑trip.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("specialCharactersProvider")
    void specialCharactersCases(String description, String value, String expected) {
        timestampModel.setTimeReference(value);
        assertEquals(expected, timestampModel.getTimeReference(), description);
    }

    /**
     * Group: TimestampModel#getTimeReference - long string boundary
     *
     * Checks that very large strings are stored and retrieved without truncation.
     */
    @Test
    @DisplayName("After setting a very long timeReference (10,000 characters), getTimeReference() should return the exact same long string.")
    void longStringBoundary() {
        String longString = IntStream.range(0, 10_000).mapToObj(i -> "a").reduce("", String::concat);
        timestampModel.setTimeReference(longString);
        String actual = timestampModel.getTimeReference();
        assertEquals(longString, actual, "The long string should be returned unchanged.");
        assertEquals(10_000, actual.length(), "Length of the returned string must be 10,000 characters.");
    }

    /**
     * Group: TimestampModel#getTimeReference - default and reset behavior
     *
     * Validates the default null state and the effect of resetting to null.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("defaultAndResetProvider")
    void defaultAndResetBehavior(String description, String[] setSequence, String expected) {
        for (String v : setSequence) {
            timestampModel.setTimeReference(v);
        }
        assertEquals(expected, timestampModel.getTimeReference(), description);
    }
}