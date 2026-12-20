package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_toString_Test {

    private TestPatternLayout layout;

    /**
     * Concrete implementation used for the tests.
     *
     * <p>Only {@code doLayout} needs to be implemented; the body simply returns
     * the supplied event. This keeps the class lightweight while satisfying the
     * contract of {@link PatternLayoutBase}.</p>
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // The default converter map is not relevant for the toString() test.
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(String event) {
            // Minimal implementation – just return the event unchanged.
            return event;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestPatternLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        layout = null;
    }

    /**
     * Supplies the different pattern values used by the parameterized test above.
     *
     * @return a stream of arguments: pattern string, description
     */
    private static Stream<Arguments> patternProvider() {
        // Very long pattern (300 characters) – longer than the initial StringBuilder size (256)
        StringBuilder longBuilder = new StringBuilder();
        for (int i = 0; i < 300; i++) {
            longBuilder.append('a');
        }
        String longPattern = longBuilder.toString();
        return Stream.of(Arguments.of(null, "When the pattern has never been set (null)"), Arguments.of("", "When the pattern is set to an empty string"), Arguments.of("%d{HH:mm:ss.SSS} %-5level %logger{36} - %msg%n", "Typical Logback conversion words and whitespace"), Arguments.of("Pattern with \"quotes\" and \\ backslashes", "Pattern includes double quotes and backslashes"), Arguments.of("\n\r", "Pattern contains newline and carriage‑return characters"), Arguments.of("\t", "Pattern is a single tab character"), Arguments.of("こんにちは", "Pattern includes Unicode (Japanese) characters"), Arguments.of("  leading trailing  ", "Pattern has leading and trailing spaces"), Arguments.of("%% literal percent", "Pattern contains double percent signs"), Arguments.of("pattern's test", "Pattern includes a single quote"), Arguments.of(longPattern, "Pattern of length 300 (greater than initial StringBuilder size)"), Arguments.of("\u2603", "Pattern contains a Unicode snowman character"));
    }

    @Test
    void toString_ShouldReturnClassNameAndPatternInExpectedFormat() {
        // GIVEN
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        layout.setPattern(expectedPattern);
        // WHEN
        String actual = layout.toString();
        // THEN
        // Expected format: <fully‑qualified‑class‑name>("pattern")
        String expectedPrefix = layout.getClass().getName() + "(\"";
        String expectedSuffix = "\")";
        assertTrue(actual.startsWith(expectedPrefix), () -> "Result should start with class name and opening quote, but was: " + actual);
        assertTrue(actual.endsWith(expectedSuffix), () -> "Result should end with closing quote and parenthesis, but was: " + actual);
        // Extract the pattern part from the string and verify it matches the one set.
        String extractedPattern = actual.substring(expectedPrefix.length(), actual.length() - expectedSuffix.length());
        assertEquals(expectedPattern, extractedPattern, "The pattern embedded in toString() does not match the pattern set on the layout.");
    }

    /**
     * Parameterized test that verifies {@code toString()} correctly embeds a wide variety
     * of pattern strings, including {@code null}, empty strings, whitespace, special
     * characters, Unicode, and very long patterns.
     *
     * <p>The test builds the expected representation dynamically using the runtime
     * class name, so it works regardless of the package or class name of the concrete
     * layout implementation.</p>
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("patternProvider")
    void toString_ShouldRenderVariousPatterns(String pattern, String description) {
        // GIVEN – set the pattern only if it is non‑null (null means “never set”)
        if (pattern != null) {
            layout.setPattern(pattern);
        }
        // WHEN
        String actual = layout.toString();
        // THEN – verify the overall format
        String expectedPrefix = layout.getClass().getName() + "(\"";
        String expectedSuffix = "\")";
        assertTrue(actual.startsWith(expectedPrefix), () -> "Result should start with class name and opening quote, but was: " + actual);
        assertTrue(actual.endsWith(expectedSuffix), () -> "Result should end with closing quote and parenthesis, but was: " + actual);
        // Extract the pattern part and compare with the expected value.
        String extracted = actual.substring(expectedPrefix.length(), actual.length() - expectedSuffix.length());
        // For a never‑set pattern the field is {@code null} and toString() uses the literal "null".
        String expectedEmbedded = (pattern == null) ? "null" : pattern;
        assertEquals(expectedEmbedded, extracted, "Embedded pattern does not match expected for case: " + description);
    }

    /**
     * Verifies that changing the pattern after a first call to {@code toString()}
     * is reflected in subsequent calls.
     */
    @Test
    void toString_ShouldReflectPatternUpdates() {
        // FIRST CALL
        layout.setPattern("first");
        String first = layout.toString();
        // SECOND CALL – change the pattern
        layout.setPattern("second");
        String second = layout.toString();
        // Build the expected prefixes/suffixes once
        String prefix = layout.getClass().getName() + "(\"";
        String suffix = "\")";
        assertAll(() -> assertTrue(first.startsWith(prefix) && first.endsWith(suffix), "First call does not follow the expected format"), () -> assertTrue(second.startsWith(prefix) && second.endsWith(suffix), "Second call does not follow the expected format"), () -> {
            String extractedFirst = first.substring(prefix.length(), first.length() - suffix.length());
            assertEquals("first", extractedFirst, "First embedded pattern mismatch");
        }, () -> {
            String extractedSecond = second.substring(prefix.length(), second.length() - suffix.length());
            assertEquals("second", extractedSecond, "Second embedded pattern mismatch");
        });
    }
}
