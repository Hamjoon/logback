package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.function.Consumer;
import java.util.stream.Stream;

class UnsynchronizedAppenderBase_getName_Test {

    private TestAppender appender;

    /**
     * Simple concrete implementation of {@link UnsynchronizedAppenderBase}.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually append anything.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender if it was started; safe even if never started.
        if (appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Provides test data for the first group of scenarios.  Each case sets a name
     * (or leaves it unset) and optionally starts/stops the appender before the
     * assertion.
     */
    private static Stream<Arguments> basicNameScenarios() {
        return Stream.of(// 1. default value – already covered by explicit test but kept for completeness
        Arguments.of("Default name is null", (Consumer<TestAppender>) a -> {
        }, // no action
        null), // 2. regular name
        Arguments.of("Regular name set via setName()", (Consumer<TestAppender>) a -> a.setName("MyAppender"), "MyAppender"), // 3. empty string
        Arguments.of("Empty string name", (Consumer<TestAppender>) a -> a.setName(""), ""), // 4. leading/trailing spaces preserved
        Arguments.of("Name with leading/trailing spaces", (Consumer<TestAppender>) a -> a.setName("   spaced name   "), "   spaced name   "), // 5. Unicode and emoji characters
        Arguments.of("Unicode & emoji name", (Consumer<TestAppender>) a -> a.setName("特殊字符🚀"), "特殊字符🚀"), // 6. Very long name
        Arguments.of("Very long name", (Consumer<TestAppender>) a -> a.setName("aVeryLongAppenderNameThatExceedsTypicalLengthsAndContainsMultipleSegmentsToTestMemoryHandling"), "aVeryLongAppenderNameThatExceedsTypicalLengthsAndContainsMultipleSegmentsToTestMemoryHandling"), // 7. Name after start/stop lifecycle
        Arguments.of("Name after start/stop", (Consumer<TestAppender>) a -> {
            a.start();
            a.stop();
            a.setName("AfterStart");
        }, "AfterStart"));
    }

    /**
     * Provides test data for the second group of scenarios, covering null handling,
     * whitespace, special characters, multiple setName calls, and setting the name
     * after the appender has been started.
     */
    private static Stream<Arguments> edgeCaseNameScenarios() {
        return Stream.of(// 1. Explicit null assignment
        Arguments.of("Explicit null assignment via setName(null)", (Consumer<TestAppender>) a -> a.setName(null), null), // 2. Leading newline character
        Arguments.of("Name with leading newline", (Consumer<TestAppender>) a -> a.setName("\nNewLine"), "\nNewLine"), // 3. Leading tab character
        Arguments.of("Name with leading tab", (Consumer<TestAppender>) a -> a.setName("\tTabbed"), "\tTabbed"), // 4. Whitespace‑only name (three spaces)
        Arguments.of("Whitespace‑only name (three spaces)", (Consumer<TestAppender>) a -> a.setName("   "), "   "), // 5. Name containing double quotes
        Arguments.of("Name with double quotes", (Consumer<TestAppender>) a -> a.setName("NameWith\"Quotes\""), "NameWith\"Quotes\""), // 6. Name containing a backslash
        Arguments.of("Name with backslash", (Consumer<TestAppender>) a -> a.setName("NameWith\\Backslash"), "NameWith\\Backslash"), // 7. setName after start (should update name)
        Arguments.of("setName after start", (Consumer<TestAppender>) a -> {
            a.start();
            a.setName("AfterStartSet");
        }, "AfterStartSet"), // 8. Multiple setName calls – last one wins
        Arguments.of("Multiple setName calls – last value wins", (Consumer<TestAppender>) a -> {
            a.setName("First");
            a.setName("Second");
        }, "Second"), // 9. Surrogate‑pair emoji
        Arguments.of("Name with surrogate‑pair emoji", (Consumer<TestAppender>) a -> a.setName("😀"), "😀"), // 10. Name built from a char array
        Arguments.of("Name constructed from char array", (Consumer<TestAppender>) a -> {
            char[] chars = { 'F', 'r', 'o', 'm', 'C', 'h', 'a', 'r', 'A', 'r', 'r', 'a', 'y' };
            a.setName(new String(chars));
        }, "FromCharArray"));
    }

    @Test
    @DisplayName("getName() returns null when name has not been set")
    void getNameReturnsNullWhenUnset() {
        // Given: a freshly created appender with no name assigned.
        // When:
        String name = appender.getName();
        // Then:
        assertNull(name, "Expected name to be null when not set");
    }

    @Test
    @DisplayName("getName() returns the value previously set via setName(String)")
    void getNameReturnsSetValue() {
        // Given:
        String expectedName = "myTestAppender";
        appender.setName(expectedName);
        // When:
        String actualName = appender.getName();
        // Then:
        assertEquals(expectedName, actualName, "getName() should return the name that was set");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("basicNameScenarios")
    @DisplayName("UnsynchronizedAppenderBase.getName() – basic scenarios")
    void testBasicNameScenarios(String description, Consumer<TestAppender> setup, String expected) {
        // Apply the scenario‑specific setup.
        setup.accept(appender);
        // Retrieve the name.
        String actual = appender.getName();
        // Assert according to the expected value (null vs non‑null).
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertEquals(expected, actual, description);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("edgeCaseNameScenarios")
    @DisplayName("UnsynchronizedAppenderBase.getName() – edge‑case scenarios")
    void testEdgeCaseNameScenarios(String description, Consumer<TestAppender> setup, String expected) {
        // Apply the scenario‑specific setup.
        setup.accept(appender);
        // Retrieve the name.
        String actual = appender.getName();
        // Assert according to the expected value (null vs non‑null).
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertEquals(expected, actual, description);
        }
    }
}
