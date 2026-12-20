package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_setPattern_Test {

    private TestHTMLLayoutBase layout;

    /**
     * Concrete subclass used for testing.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // No converters are needed for the setPattern test.
            return new HashMap<>();
        }

        @Override
        public String doLayout(Object event) {
            // Simple stub implementation for testing purposes.
            // The actual layout content is irrelevant for the setPattern tests.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestHTMLLayoutBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference; helps GC in larger test suites.
        layout = null;
    }

    /**
     * Provides a stream of pattern strings together with a short description.
     * The description is only used for readability in the test name.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> patternProvider() {
        return Stream.of(// Group: HTMLLayoutBase#setPattern
        arguments("%msg%n", "Typical non‑empty pattern"), arguments("", "Empty string pattern"), arguments("aVeryLongPatternStringThatRepeats1234567890abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ", "Very long pattern string"), arguments("   ", "Three spaces only"), arguments("%msg%n%throwable", "Pattern with two conversion specifiers"), arguments("日志%msg", "Pattern containing Unicode characters"), arguments("\\%msg\\n", "Pattern with escaped percent and backslash"), arguments("  %msg  ", "Pattern with leading/trailing spaces"), arguments("!@#$%^&*()_+-=[]{}|;':\",.<>/?", "Pattern composed solely of punctuation"), arguments("%date %level %logger %msg", "Typical multi‑converter pattern"));
    }

    @Test
    @DisplayName("setPattern should store the provided pattern")
    void testSetPatternStoresValue() {
        // GIVEN
        String expectedPattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        // WHEN
        layout.setPattern(expectedPattern);
        // THEN
        assertEquals(expectedPattern, layout.getPattern(), "The pattern stored by setPattern should be returned by getPattern");
    }

    @Test
    @DisplayName("setPattern should allow null values")
    void testSetPatternAcceptsNull() {
        // GIVEN
        String nullPattern = null;
        // WHEN
        layout.setPattern(nullPattern);
        // THEN
        assertNull(layout.getPattern(), "When a null pattern is set, getPattern should return null");
    }

    @ParameterizedTest(name = "setPattern(''{0}'') → getPattern() returns same value – {1}")
    @MethodSource("patternProvider")
    void testSetPatternVarious(String pattern, String description) {
        // WHEN
        layout.setPattern(pattern);
        // THEN
        assertEquals(pattern, layout.getPattern(), () -> "Pattern should be stored unchanged for case: " + description);
    }

    @Test
    @DisplayName("setPattern should overwrite previous value on successive calls")
    void testSetPatternMultipleSuccessiveCalls() {
        // GIVEN
        String firstPattern = "firstPattern";
        String secondPattern = "secondPattern";
        // WHEN
        layout.setPattern(firstPattern);
        layout.setPattern(secondPattern);
        // THEN
        assertEquals(secondPattern, layout.getPattern(), "After two successive calls, the pattern must equal the last supplied value");
    }

    @Test
    @DisplayName("setPattern should store null when supplied after a non‑null value")
    void testSetPatternNullAfterNonNull() {
        // GIVEN
        layout.setPattern("%msg%n");
        // WHEN
        layout.setPattern(null);
        // THEN
        assertNull(layout.getPattern(), "Setting null after a non‑null pattern should result in a null internal state");
    }
}
