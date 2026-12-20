package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class TimestampModel_setDatePattern_Test {

    /**
     * Instance under test.
     */
    private TimestampModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        model = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector in long test runs.
        model = null;
    }

    /**
     * Provides a stream of arguments for the parameterized test.
     * Each argument consists of the input pattern (may be {@code null})
     * and the expected value returned by {@link TimestampModel#getDatePattern()}.
     */
    private static Stream<Arguments> provideDatePatterns() {
        // Typical ISO pattern
        String iso = "yyyy-MM-dd HH:mm:ss";
        // Empty string
        String empty = "";
        // Pattern with embedded quotes and timezone offset
        String tzPattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
        // Pattern with leading/trailing whitespace
        String whitespace = "   yyyy/MM/dd   ";
        // Compact numeric pattern
        String compact = "yyyyMMddHHmmss";
        // Unicode emoji pattern
        String unicode = "😀-yyyy-🗓";
        // Logback‑style pattern with braces
        String logbackStyle = "%d{HH:mm:ss.SSS}";
        // Very long pattern (1000 'a' characters)
        String longPattern = "a".repeat(1000);
        return Stream.of(Arguments.of(iso, iso), Arguments.of(empty, empty), Arguments.of(null, null), Arguments.of(tzPattern, tzPattern), Arguments.of(whitespace, whitespace), Arguments.of(compact, compact), Arguments.of(unicode, unicode), Arguments.of(logbackStyle, logbackStyle), Arguments.of(longPattern, longPattern));
    }

    @Test
    @DisplayName("setDatePattern stores the supplied pattern")
    void setDatePattern_ShouldStoreProvidedValue() {
        // GIVEN
        String expectedPattern = "yyyy-MM-dd HH:mm:ss.SSS";
        // WHEN
        model.setDatePattern(expectedPattern);
        // THEN
        assertEquals(expectedPattern, model.getDatePattern(), "The datePattern getter should return the value set via setDatePattern");
    }

    @Test
    @DisplayName("setDatePattern accepts null")
    void setDatePattern_ShouldAcceptNull() {
        // GIVEN
        String expectedPattern = null;
        // WHEN
        model.setDatePattern(expectedPattern);
        // THEN
        assertNull(model.getDatePattern(), "The datePattern getter should return null when setDatePattern is called with null");
    }

    @ParameterizedTest(name = "setDatePattern with pattern: \"{0}\"")
    @MethodSource("provideDatePatterns")
    @DisplayName("setDatePattern stores various patterns correctly")
    void setDatePattern_ShouldStoreVariousPatterns(String inputPattern, String expectedPattern) {
        // WHEN
        model.setDatePattern(inputPattern);
        // THEN
        assertEquals(expectedPattern, model.getDatePattern(), () -> "Expected getDatePattern() to return the same value that was set.");
    }

    @Test
    @DisplayName("setDatePattern called twice – second value overrides the first")
    void setDatePattern_Twice_ShouldOverrideFirstValue() {
        // GIVEN
        String first = "initial";
        String second = "override";
        // WHEN
        model.setDatePattern(first);
        model.setDatePattern(second);
        // THEN
        assertEquals(second, model.getDatePattern(), "The second call to setDatePattern should overwrite the previous value.");
    }
}
