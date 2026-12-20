package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;

class HTMLLayoutBase_getPattern_Test {

    private TestHTMLLayoutBase layout;

    /**
     * Minimal concrete subclass used for testing.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // The base class does not rely on the content of this map for the
            // {@code getPattern()} method, so an empty map is sufficient.
            return Collections.emptyMap();
        }

        // --------------------------------------------------------------------
        // The abstract {@code doLayout(Object)} method must be implemented.
        // For the purpose of these tests the concrete implementation is
        // irrelevant – we simply return an empty string.
        // --------------------------------------------------------------------
        @Override
        public String doLayout(Object event) {
            return "";
        }
    }

    /**
     * -----------------------------------------------------------------------
     * Helper class for parameterised test data
     * -----------------------------------------------------------------------
     */
    private static class PatternTestCase {

        final String pattern;

        final String description;

        PatternTestCase(String pattern, String description) {
            this.pattern = pattern;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestHTMLLayoutBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and to ensure no accidental reuse.
        layout = null;
    }

    private static Stream<PatternTestCase> patternProvider() {
        return Stream.of(new PatternTestCase("%d{HH:mm:ss.SSS} %-5level %logger{36} - %msg%n", "Typical non‑empty conversion pattern"), new PatternTestCase("", "Empty pattern string should be returned as‑is"), new PatternTestCase(null, "Explicit null should be reflected by getPattern()"));
    }

    @Test
    void getPattern_ReturnsNull_WhenPatternNotSet() {
        // Given: a newly created layout (pattern is never set)
        // When:
        String result = layout.getPattern();
        // Then:
        assertNull(result, "Pattern should be null if it has not been set");
    }

    @Test
    void getPattern_ReturnsValue_AfterPatternIsSet() {
        // Given:
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger - %msg%n";
        layout.setPattern(expectedPattern);
        // When:
        String actualPattern = layout.getPattern();
        // Then:
        assertEquals(expectedPattern, actualPattern, "getPattern() should return the pattern that was set via setPattern()");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("patternProvider")
    void getPattern_AfterSetVariousValues(PatternTestCase tc) {
        // Given:
        layout.setPattern(tc.pattern);
        // When:
        String actual = layout.getPattern();
        // Then:
        assertEquals(tc.pattern, actual, "getPattern() must return exactly the value passed to setPattern()");
    }

    @Test
    void getPattern_IsUnaffected_ByTitleChange() {
        // Given: set a known pattern
        String expectedPattern = "%msg";
        layout.setPattern(expectedPattern);
        // Change another mutable field (title)
        layout.setTitle("My Custom Title");
        // When:
        String actualPattern = layout.getPattern();
        // Then:
        assertEquals(expectedPattern, actualPattern, "Changing title must not alter the stored pattern");
    }

    @Test
    void getPattern_IsUnaffected_ByCssBuilderChange() {
        // Given: set a known pattern
        String expectedPattern = "%msg";
        layout.setPattern(expectedPattern);
        // Replace cssBuilder with a mock – the layout does not use it for getPattern()
        CssBuilder mockCssBuilder = Mockito.mock(CssBuilder.class);
        layout.setCssBuilder(mockCssBuilder);
        // When:
        String actualPattern = layout.getPattern();
        // Then:
        assertEquals(expectedPattern, actualPattern, "Changing cssBuilder must not affect the stored pattern");
    }
}
