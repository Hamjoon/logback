package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.color.ConverterSupplierByClassName;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.PostCompileProcessor;
import java.util.Map;
import java.util.HashMap;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_setPattern_Test {

    /**
     * concrete instance used for the tests
     */
    private TestPatternLayoutBase layout;

    /**
     * Minimal concrete implementation of the abstract {@link PatternLayoutBase}
     * needed for testing the {@code setPattern} method.
     */
//     private static class TestPatternLayoutBase extends PatternLayoutBase<String> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // For the purpose of these tests an empty map is sufficient.
            return new HashMap<>();
        }

        @Override
        public Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // No converters are needed for the current test suite.
            return new HashMap<>();
        }
        // No additional behaviour is required for the current test suite.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        layout = new TestPatternLayoutBase();
    }

    private static Stream<Arguments> provideSetPatternCases() {
        return Stream.of(Arguments.of("%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n", "Typical Logback conversion pattern"), Arguments.of("", "Empty pattern string"), Arguments.of(null, "Null pattern"));
    }

    private static Stream<Arguments> provideWhitespaceCases() {
        return Stream.of(Arguments.of("   ", "String containing only spaces"), Arguments.of("\t\n\r", "String with tab, newline and carriage‑return"));
    }

    @Test
    void setPattern_assignsPattern() {
        // given
        String expectedPattern = "%msg%n";
        // when
        layout.setPattern(expectedPattern);
        // then
        assertEquals(expectedPattern, layout.getPattern(), "The pattern set via setPattern should be returned by getPattern");
    }

    @Test
    void setPattern_nullClearsPattern() {
        // given
        layout.setPattern("somePattern");
        // when
        layout.setPattern(null);
        // then
        assertNull(layout.getPattern(), "Setting a null pattern should result in a null value from getPattern");
    }

    /**
     * Group: setPattern
     * Covers typical pattern, empty string and null.
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\"")
    @MethodSource("provideSetPatternCases")
    void setPattern_variousInputs(String pattern, String description) {
        // when
        layout.setPattern(pattern);
        // then
        assertEquals(pattern, layout.getPattern(), "Pattern should be stored exactly as supplied. " + description);
    }

    /**
     * Group: setPatternMultipleCalls
     * Verifies that a second call overwrites the previous pattern.
     */
    @Test
    void setPattern_multipleCalls_overwritesPrevious() {
        // first call
        String first = "%msg%n";
        layout.setPattern(first);
        assertEquals(first, layout.getPattern(), "First pattern should be stored correctly.");
        // second call
        String second = "%d{ISO8601} %-5level - %msg%n";
        layout.setPattern(second);
        assertEquals(second, layout.getPattern(), "Second pattern should replace the first one.");
    }

    /**
     * Group: setPatternWhitespace
     * Checks handling of whitespace‑only and control‑character patterns.
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\"")
    @MethodSource("provideWhitespaceCases")
    void setPattern_whitespace(String pattern, String description) {
        layout.setPattern(pattern);
        assertEquals(pattern, layout.getPattern(), "Whitespace handling failed. " + description);
    }

    /**
     * Group: setPatternLongString
     * Ensures that extremely long patterns are stored without truncation.
     */
    @Test
    void setPattern_longString() {
        // Build a pattern that repeats "%msg" 1000 times.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append("%msg");
        }
        String longPattern = sb.toString();
        layout.setPattern(longPattern);
        assertEquals(longPattern, layout.getPattern(), "Long pattern should be stored unchanged.");
    }

    /**
     * Group: setPatternSpecialChars
     * Verifies that percent signs, escaped percents and exception converters are kept verbatim.
     */
    @Test
    void setPattern_specialCharacters() {
        String pattern = "%d{HH:mm:ss} %-5level [%thread] %logger{36} - %msg %ex{full} %% %n";
        layout.setPattern(pattern);
        assertEquals(pattern, layout.getPattern(), "Pattern containing special conversion words and escaped percent should be stored exactly.");
    }

    /**
     * Group: setPatternUnicode
     * Checks that Unicode characters survive the set/get round‑trip.
     */
    @Test
    void setPattern_unicodeCharacters() {
        String pattern = "%msg – 測試";
        layout.setPattern(pattern);
        assertEquals(pattern, layout.getPattern(), "Unicode characters must be preserved in the stored pattern.");
    }

    /**
     * Group: setPatternEmbeddedNullChar
     * Validates that an embedded Java null character does not truncate the stored string.
     */
    @Test
    void setPattern_embeddedNullChar() {
        String pattern = "%msg\u0000%thread";
        layout.setPattern(pattern);
        assertEquals(pattern, layout.getPattern(), "Pattern containing an embedded null character should be stored unchanged.");
    }
}