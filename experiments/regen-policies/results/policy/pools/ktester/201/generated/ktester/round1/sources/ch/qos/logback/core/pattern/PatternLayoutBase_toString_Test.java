package ch.qos.logback.core.pattern;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_toString_Test {

    private TestPatternLayout layout;

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase}.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No converters are needed for the toString() test.
            return Collections.emptyMap();
        }

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // No converters are needed for the toString() test.
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(String event) {
            // Simple pass‑through implementation – the actual formatting is irrelevant for the test.
            return event;
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        layout = new TestPatternLayout();
    }

    //     @AfterEach
    void teardownAfterEach() {
        layout = null;
    }

    /**
     * Supplies the diverse pattern values required by {@link #toString_includesClassNameAndPattern(String)}.
     *
     * @return a stream of arguments, each containing a single pattern string
     */
    static Stream<Arguments> patternProvider() {
        // A very long pattern (300+ characters) to ensure no truncation occurs.
        StringBuilder longPatternBuilder = new StringBuilder();
        for (int i = 0; i < 350; i++) {
            longPatternBuilder.append('a');
        }
        String longPattern = longPatternBuilder.toString();
        return Stream.of(// null pattern – should be rendered as the literal "null"
        Arguments.of((String) null), // empty pattern – nothing between the quotes
        Arguments.of(""), // typical Logback conversion pattern
        Arguments.of("%d{HH:mm:ss} %-5level %logger{36} - %msg%n"), // pattern containing double‑quote characters (they are not escaped)
        Arguments.of("User \"John\" logged in"), // pattern with control characters (newline and tab)
        Arguments.of("Line1\nLine2\tEnd"), // simple pattern – also used by the repeated‑invocation test
        Arguments.of("%msg"), // pattern consisting only of whitespace
        Arguments.of("   "), // pattern containing single‑quote characters
        Arguments.of("User 'Alice' logged out"), // Windows file‑path with backslashes
        Arguments.of("Path C:\\temp\\log.txt"), // Unicode character (snowman)
        Arguments.of("Unicode ☃ snowman"), // very long pattern (300+ characters)
        Arguments.of(longPattern), // pattern with mixed specifiers, escaped percent and curly braces
        Arguments.of("Mixed %d{yyyy-MM-dd} and literal %% and {} braces"), // literal backslash followed by 'n' (i.e., the characters '\' and 'n')
        Arguments.of("Line1\\nLine2"));
    }

    @ParameterizedTest
    @MethodSource("patternProvider")
    void toString_includesClassNameAndPattern(String pattern) {
        // given – set the pattern (the method tolerates {@code null})
        layout.setPattern(pattern);
        // when – obtain the string representation
        String result = layout.toString();
        // then – the result must be "<class-name>(\"<pattern>\")"
        // {@code String.valueOf} turns {@code null} into the literal "null"
        String expected = layout.getClass().getName() + "(\"" + String.valueOf(pattern) + "\")";
        assertEquals(expected, result);
    }

    @Test
    void toString_handlesNullPatternGracefully() {
        // given – explicitly set to null
        layout.setPattern(null);
        // when
        String result = layout.toString();
        // then
        String expected = TestPatternLayout.class.getName() + "(\"null\")";
        assertEquals(expected, result);
    }

    /**
     * Verifies that repeated calls to {@code toString()} after a pattern is set
     * return a consistent result.
     */
    @Test
    void toString_isIdempotentAfterSettingPattern() {
        // given – a simple pattern
        String pattern = "%msg";
        layout.setPattern(pattern);
        // when – call toString() multiple times
        String first = layout.toString();
        String second = layout.toString();
        // then – both results must be identical and match the expected format
        String expected = layout.getClass().getName() + "(\"" + pattern + "\")";
        assertEquals(expected, first);
        assertEquals(expected, second);
        assertEquals(first, second, "toString() should be idempotent");
    }
}
