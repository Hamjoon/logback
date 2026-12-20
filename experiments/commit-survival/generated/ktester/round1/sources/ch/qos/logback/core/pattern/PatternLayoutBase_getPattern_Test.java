package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_getPattern_Test {

    private TestPatternLayout layout;

    /**
     * Concrete test implementation of the abstract {@link PatternLayoutBase}.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No default converters needed for these tests.
            return Collections.emptyMap();
        }

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            // For simplicity return the instance map (which is empty by default).
            return getInstanceConverterMap();
        }

        @Override
        public Map<String, String> getInstanceConverterMap() {
            // Use the map provided by the base class.
            return super.getInstanceConverterMap();
        }

        @Override
        public String getPresentationHeader() {
            // Not used in the current tests.
            return null;
        }

        @Override
        protected String getPresentationHeaderPrefix() {
            // Not used in the current tests.
            return null;
        }

        /**
         * Minimal implementation of the abstract {@code doLayout} method.
         * The tests never invoke {@code doLayout}, so we simply return an empty
         * string to satisfy the contract.
         */
        @Override
        public String doLayout(Object event) {
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestPatternLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        layout = null;
    }

    /**
     * Supplies all test scenarios described in the JSON specification.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>String[]   – the sequence of arguments passed to {@code setPattern(...)} in order.</li>
     *   <li>String     – the expected result of {@code getPattern()} (null is represented by {@code null}).</li>
     *   <li>boolean    – whether the test should also verify reference identity (same object).</li>
     *   <li>String     – a human‑readable description used as the test name.</li>
     * </ul>
     */
    private static Stream<Arguments> patternScenarios() {
        return Stream.of(// Default behaviour – already covered by a dedicated test, but kept for completeness
        Arguments.of(new String[] {}, null, false, "Default behavior (no pattern set)"), // Set a non‑empty pattern
        Arguments.of(new String[] { "%d{HH:mm:ss.SSS} [%thread] %-5level %logger - %msg%n" }, "%d{HH:mm:ss.SSS} [%thread] %-5level %logger - %msg%n", false, "Set a non‑empty pattern"), // Set an empty pattern
        Arguments.of(new String[] { "" }, "", false, "Set an empty pattern"), // Set pattern to null
        Arguments.of(new String[] { null }, null, false, "Set pattern to null"), // Pattern reference identity
        Arguments.of(new String[] { "IDENTITY_TEST" }, "IDENTITY_TEST", true, "Pattern reference identity"), // Whitespace‑only pattern
        Arguments.of(new String[] { "   \t  " }, "   \t  ", false, "Whitespace‑only pattern"), // Pattern containing newline characters
        Arguments.of(new String[] { "%msg%n%newline%throwable" }, "%msg%n%newline%throwable", false, "Pattern containing newline characters"), // Unicode characters in pattern
        Arguments.of(new String[] { "日志-%d{HH:mm:ss}-%level-✓" }, "日志-%d{HH:mm:ss}-%level-✓", false, "Unicode characters in pattern"), // Pattern with leading and trailing spaces
        Arguments.of(new String[] { "  %logger %-5level %msg%n  " }, "  %logger %-5level %msg%n  ", false, "Pattern with leading and trailing spaces"), // Multiple setPattern calls – last value wins
        Arguments.of(new String[] { "FIRST_PATTERN", "SECOND_PATTERN" }, "SECOND_PATTERN", false, "Multiple setPattern calls – last value wins"), // Reset pattern to null after a non‑null value
        Arguments.of(new String[] { "TEMP_PATTERN", null }, null, false, "Reset pattern to null after a non‑null value"), // Reset pattern to empty string after a non‑null value
        Arguments.of(new String[] { "NON_EMPTY", "" }, "", false, "Reset pattern to empty string after a non‑null value"), // Pattern unchanged after invoking start()
        Arguments.of(new String[] { "%d{HH:mm:ss} %msg%n" }, "%d{HH:mm:ss} %msg%n", false, "Pattern unchanged after invoking start()"), // Pattern unchanged after toggling outputPatternAsHeader
        Arguments.of(new String[] { "%level %msg%n" }, "%level %msg%n", false, "Pattern unchanged after toggling outputPatternAsHeader"), // Pattern reference after successive identical setPattern calls
        Arguments.of(new String[] { "SAME_REF", "SAME_REF" }, "SAME_REF", true, "Pattern reference after successive identical setPattern calls"));
    }

    @Test
    void getPattern_ShouldReturnNull_WhenPatternNotSet() {
        // Given – a newly created layout (pattern not set)
        // When
        String pattern = layout.getPattern();
        // Then
        assertNull(pattern, "Pattern should be null before it is set");
    }

    @Test
    void setPattern_ThenGetPattern_ShouldReturnSameValue() {
        // Given
        String expected = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        // When
        layout.setPattern(expected);
        // Then
        assertEquals(expected, layout.getPattern(), "getPattern should return the value previously set via setPattern");
    }

    @Test
    void toString_ShouldIncludeClassNameAndPattern() {
        // Given
        String pattern = "%msg";
        layout.setPattern(pattern);
        String expected = layout.getClass().getName() + "(\"" + pattern + "\")";
        // When
        String actual = layout.toString();
        // Then
        assertEquals(expected, actual, "toString should format as ClassName(\"pattern\")");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("patternScenarios")
    void getPattern_VariousScenarios(String[] setCalls, String expected, boolean checkReferenceIdentity, String description) {
        // Apply each setPattern call in order.
        for (String p : setCalls) {
            layout.setPattern(p);
        }
        // Verify the stored pattern matches the expectation.
        if (expected == null) {
            assertNull(layout.getPattern(), description);
        } else {
            assertEquals(expected, layout.getPattern(), description);
        }
        // If the scenario demands reference‑identity verification, ensure the
        // object returned by getPattern() is the exact same instance that was
        // passed in the last setPattern call.
        if (checkReferenceIdentity && setCalls.length > 0) {
            String lastArgument = setCalls[setCalls.length - 1];
            if (lastArgument != null) {
                assertSame(lastArgument, layout.getPattern(), description + " – reference identity must be preserved");
            }
        }
    }

    @Test
    void patternUnchangedAfterStart() {
        // Given
        String pattern = "%d{HH:mm:ss} %msg%n";
        layout.setPattern(pattern);
        // When
        // start should not alter the stored pattern
        layout.start();
        // Then
        assertEquals(pattern, layout.getPattern(), "Calling start() must not modify the stored pattern");
    }

    @Test
    void patternUnchangedAfterToggleOutputPatternAsHeader() {
        // Given
        String pattern = "%level %msg%n";
        layout.setPattern(pattern);
        // When
        // flag change should be independent of pattern storage
        layout.setOutputPatternAsHeader(true);
        // Then
        assertEquals(pattern, layout.getPattern(), "Toggling outputPatternAsHeader must not affect the stored pattern");
    }
}
