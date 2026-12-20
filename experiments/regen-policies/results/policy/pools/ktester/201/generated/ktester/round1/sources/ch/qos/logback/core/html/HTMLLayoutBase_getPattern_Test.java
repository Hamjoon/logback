package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class HTMLLayoutBase_getPattern_Test {

    private HTMLLayoutBase<Object> layout;

    /**
     * Concrete implementation of the abstract {@link HTMLLayoutBase} for testing purposes.
     * Only the {@code doLayout} method is required to be implemented; the body can be trivial
     * because the tests focus solely on {@code getPattern()}, {@code setPattern()}, {@code start()}
     * and {@code stop()} behaviour.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // The default converter map is not relevant for the getPattern tests,
            // so we simply return an empty map.
            return new HashMap<>();
        }

        @Override
        public String doLayout(Object event) {
            // A minimal implementation – the actual content is irrelevant for the tests.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        layout = new TestHTMLLayoutBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        layout = null;
    }

    /**
     * Provides a stream of pattern strings together with the expected value
     * returned by {@code getPattern()} after the pattern has been set.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> patternProvider() {
        return Stream.of(// Typical pattern (matches the second JSON case)
        org.junit.jupiter.params.provider.Arguments.of("%d{HH:mm:ss.SSS} [%thread] %-5level %logger - %msg%n", "%d{HH:mm:ss.SSS} [%thread] %-5level %logger - %msg%n", "Typical conversion pattern"), // Empty string (already covered by a dedicated test, but kept for completeness)
        org.junit.jupiter.params.provider.Arguments.of("", "", "Empty string pattern"), // Whitespace only
        org.junit.jupiter.params.provider.Arguments.of("   ", "   ", "Whitespace‑only pattern should be stored unchanged"), // Complex pattern with date format, logger length limit and newline
        org.junit.jupiter.params.provider.Arguments.of("%d{yyyy-MM-dd HH:mm:ss} %-5level %logger{36} - %msg%n", "%d{yyyy-MM-dd HH:mm:ss} %-5level %logger{36} - %msg%n", "Complex pattern containing date format, logger length limit and newline"), // Unicode characters (Chinese)
        org.junit.jupiter.params.provider.Arguments.of("日志: %msg", "日志: %msg", "Pattern containing non‑ASCII Unicode characters"));
    }

    @Test
    void getPattern_returnsNullWhenPatternNotSet() {
        // Given: a freshly created layout (pattern is never set)
        // When: we retrieve the pattern
        String result = layout.getPattern();
        // Then: the result should be null
        assertNull(result, "Pattern should be null before it is set");
    }

    @Test
    void getPattern_returnsPatternAfterSetPattern() {
        // Given
        String expectedPattern = "%msg%n%level";
        // When
        layout.setPattern(expectedPattern);
        // Then
        assertEquals(expectedPattern, layout.getPattern(), "Pattern returned by getPattern() should match the value set via setPattern()");
    }

    @Test
    void getPattern_reflectsLatestPatternWhenSetMultipleTimes() {
        // Given
        layout.setPattern("firstPattern");
        // When
        layout.setPattern("secondPattern");
        // Then
        assertEquals("secondPattern", layout.getPattern(), "Pattern should reflect the most recent value supplied to setPattern()");
    }

    @Test
    void getPattern_allowsEmptyStringPattern() {
        // Given
        String emptyPattern = "";
        // When
        layout.setPattern(emptyPattern);
        // Then
        assertEquals(emptyPattern, layout.getPattern(), "Pattern should be able to hold an empty string");
    }

    @Test
    void getPattern_allowsNullPatternExplicitlySet() {
        // Given
        layout.setPattern(null);
        // When
        String result = layout.getPattern();
        // Then
        assertNull(result, "Pattern should be null when explicitly set to null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("patternProvider")
    void getPattern_returnsExactPatternSet(String inputPattern, String expected, String description) {
        // Given
        layout.setPattern(inputPattern);
        // When
        String actual = layout.getPattern();
        // Then
        assertEquals(expected, actual, description);
    }

    @Test
    void getPattern_isUnaffectedByStart() {
        // Given a pattern is set
        String pattern = "%msg%n%level";
        layout.setPattern(pattern);
        // When start() is invoked
        layout.start();
        // Then the stored pattern must remain unchanged
        assertEquals(pattern, layout.getPattern(), "Calling start() must not modify the pattern");
    }

    @Test
    void getPattern_isUnaffectedByStopStartCycle() {
        // Given a pattern is set
        String pattern = "%d{HH:mm:ss} %msg";
        layout.setPattern(pattern);
        // When the layout is started, stopped, and started again
        layout.start();
        // LayoutBase implements stop()
        layout.stop();
        layout.start();
        // Then the pattern should still be the original one
        assertEquals(pattern, layout.getPattern(), "Pattern must survive a stop/start lifecycle cycle");
    }

    @Test
    void getPattern_returnsMostRecentPatternAfterReplacement() {
        // Given an initial pattern
        layout.setPattern("%msg");
        // When it is replaced by a new pattern
        layout.setPattern("%level - %msg");
        // Then getPattern() should return the newest value
        assertEquals("%level - %msg", layout.getPattern(), "Pattern should reflect the most recent value after replacement");
    }
}
