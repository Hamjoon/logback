package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_setPattern_Test {

    private HTMLLayoutBase<Object> layout;

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} for testing.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // The default map is not relevant for the setPattern tests.
            return new HashMap<>();
        }

        @Override
        public String doLayout(Object event) {
            // Simple stub implementation – the tests never invoke doLayout,
            // they only verify pattern handling.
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
        // No per‑test cleanup needed.
        layout = null;
    }

    /**
     * Supplies a stream of arguments for {@link #setPattern_various(String, String, String)}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>a description (used as the assertion message),</li>
     *   <li>the input pattern passed to {@code setPattern},</li>
     *   <li>the expected pattern returned by {@code getPattern}.</li>
     * </ul>
     */
    private static Stream<Arguments> providePatternCases() {
        // Very long pattern: 1000 repetitions of 'a'
        String longPattern = "a".repeat(1000);
        return Stream.of(Arguments.of("Typical conversion pattern; after calling setPattern the stored pattern should be exactly the same string.", "%d{HH:mm:ss.SSS} [%thread] %-5level %logger - %msg%n", "%d{HH:mm:ss.SSS} [%thread] %-5level %logger - %msg%n"), Arguments.of("Empty string pattern; verifies that an empty pattern is accepted and retrieved unchanged.", "", ""), Arguments.of("Null pattern; ensures that setPattern accepts null without throwing and getPattern returns null.", null, null), Arguments.of("Very long pattern (1000 'a' characters) to test handling of large strings.", longPattern, longPattern), Arguments.of("Pattern containing special conversion words and braces; checks that the raw string is stored unchanged.", "%msg%newline%date{HH:mm:ss}", "%msg%newline%date{HH:mm:ss}"), Arguments.of("Pattern consisting only of whitespace; verifies that whitespace is preserved.", "   ", "   "));
    }

    @Test
    @DisplayName("setPattern should store the supplied pattern")
    void setPattern_storesPattern() {
        // given
        String expectedPattern = "%msg%n";
        // when
        layout.setPattern(expectedPattern);
        // then
        assertEquals(expectedPattern, layout.getPattern(), "The pattern retrieved via getPattern() should match the one set.");
    }

    @Test
    @DisplayName("setPattern should allow null values")
    void setPattern_allowsNull() {
        // given
        String expectedPattern = null;
        // when
        layout.setPattern(expectedPattern);
        // then
        assertNull(layout.getPattern(), "The pattern should be null after setting a null value.");
    }

    @Test
    @DisplayName("setPattern should not modify unrelated fields")
    void setPattern_doesNotAffectOtherFields() {
        // given
        // default title
        String originalTitle = layout.getTitle();
        String newPattern = "%date %level %msg%n";
        // when
        layout.setPattern(newPattern);
        // then
        assertEquals(originalTitle, layout.getTitle(), "Setting the pattern must not change the title.");
        assertEquals(newPattern, layout.getPattern(), "Pattern must be stored correctly.");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("providePatternCases")
    @DisplayName("setPattern stores various patterns correctly")
    void setPattern_various(String description, String inputPattern, String expectedPattern) {
        // when
        layout.setPattern(inputPattern);
        // then
        assertEquals(expectedPattern, layout.getPattern(), description);
    }
}
