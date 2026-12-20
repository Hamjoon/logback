package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_toString_Test {

    private TestPatternLayout layout;

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase}.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // For the purpose of these tests the default converter map is irrelevant.
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            // Simple stub implementation – the actual content is irrelevant for the
            // toString() tests.
            return event == null ? "" : event.toString();
        }
    }

    /**
     * Another minimal concrete implementation of {@link PatternLayoutBase}.
     */
    private static class TestPatternLayoutBase extends PatternLayoutBase<Object> {

        @Override
        public java.util.Map<String, String> getDefaultConverterMap() {
            // For the purpose of these tests the default converter map is irrelevant.
            return java.util.Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            // Simple stub implementation – the actual content is irrelevant for the
            // toString() tests.
            return event == null ? "" : event.toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete implementation that we defined above.
        layout = new TestPatternLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help the garbage collector; not strictly necessary.
        layout = null;
    }

    /**
     * Supplies a diverse set of pattern values, covering typical, edge‑case and
     * special‑character scenarios.
     *
     * @return stream of arguments for the parameterized test
     */
    static Stream<Arguments> patternProvider() {
        return Stream.of(// a regular non‑empty pattern
        Arguments.of("%msg%n"), // empty string – quotes should still be present
        Arguments.of(""), // null pattern – the literal string "null" must appear
        Arguments.of((String) null), // a complex pattern with braces, spaces and format specifiers
        Arguments.of("%d{HH:mm:ss} %-5level %logger{36} - %msg%n"), // pattern containing double‑quote characters
        Arguments.of("\"quoted\""), // pattern with a newline character
        Arguments.of("line1\nline2"), // pattern with leading and trailing spaces
        Arguments.of("  %msg  "));
    }

    @Test
    void toStringIncludesClassNameAndPattern() {
        // GIVEN
        String expectedPattern = "%msg%n";
        layout.setPattern(expectedPattern);
        // WHEN
        String result = layout.toString();
        // THEN
        String expectedPrefix = layout.getClass().getName() + "(\"";
        String expected = expectedPrefix + expectedPattern + "\")";
        assertEquals(expected, result, "toString() should return the fully‑qualified class name followed by the pattern in quotes");
    }

    @Test
    void toStringHandlesNullPatternGracefully() {
        // GIVEN
        // explicitly set to null
        layout.setPattern(null);
        // WHEN
        String result = layout.toString();
        // THEN
        String expectedPrefix = layout.getClass().getName() + "(\"";
        String expected = expectedPrefix + "null" + "\")";
        assertEquals(expected, result, "When the pattern is null, toString() should embed the literal string \"null\"");
    }

    /**
     * Parameterized test that verifies {@code toString()} correctly embeds the
     * pattern (including {@code null}) inside the fully‑qualified class name.
     *
     * @param pattern the pattern to set; may be {@code null}
     */
    @ParameterizedTest
    @MethodSource("patternProvider")
    void toStringReflectsPatternCorrectly(String pattern) {
        // GIVEN – set the pattern (null is a valid value)
        layout.setPattern(pattern);
        // WHEN
        String result = layout.toString();
        // THEN – the format must be: ClassName("pattern")
        // If the pattern is null, {@code getPattern()} returns null and the string
        // concatenation in {@code PatternLayoutBase#toString()} yields the literal "null".
        String expected = layout.getClass().getName() + "(\"" + layout.getPattern() + "\")";
        assertEquals(expected, result, "toString() should return the class name followed by the pattern in quotes");
    }

    /**
     * Verifies that a subsequent change of the pattern after an initial call to
     * {@code toString()} is reflected in the new string representation.
     */
    @Test
    void toStringReflectsPatternChangeAfterInitialCall() {
        // GIVEN – set an initial pattern and call toString() once
        layout.setPattern("first");
        // ignore the result
        layout.toString();
        // WHEN – change the pattern
        layout.setPattern("second");
        String result = layout.toString();
        // THEN – the result must contain the new pattern, not the old one
        String expected = layout.getClass().getName() + "(\"second\")";
        assertEquals(expected, result, "toString() must reflect the latest pattern value after it has been changed");
    }
}
