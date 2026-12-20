package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_getPresentationHeader_Test {

    private TestPatternLayout layout;

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase}.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        /**
         * No converters are needed for these tests.
         */
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }

        /**
         * Prefix used when {@code outputPatternAsHeader} is {@code true}.
         */
        @Override
        protected String getPresentationHeaderPrefix() {
            // The prefix defined here must match the expectations in the test data.
            return "PREFIX";
        }

        /**
         * {@link Layout} requires a concrete implementation of {@code doLayout}.
         * For the purpose of these tests the actual layout logic is irrelevant,
         * therefore we simply return the supplied event unchanged.
         */
        @Override
        public String doLayout(String event) {
            return event;
        }
        /* The remaining methods are inherited from {@link LayoutBase}
         * and {@link PatternLayoutBase}. They are not required for the
         * current test scenario, so the default implementations are
         * sufficient.
         */
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestPatternLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the instance reference to help GC in long test suites.
        layout = null;
    }

    @Test
    void whenOutputPatternAsHeaderTrue_thenHeaderContainsPrefixAndPattern() {
        // given
        layout.setPattern("myPattern");
        layout.setOutputPatternAsHeader(true);
        // when
        String header = layout.getPresentationHeader();
        // then
        // The expected header is the prefix concatenated directly with the pattern,
        // without any additional separator (colon).
        assertEquals("PREFIXmyPattern", header, "Header should be the prefix followed by the pattern when outputPatternAsHeader is true");
    }

    @Test
    void whenOutputPatternAsHeaderFalse_thenHeaderDelegatesToSuper() {
        // given
        layout.setPattern("myPattern");
        layout.setOutputPatternAsHeader(false);
        // when
        String header = layout.getPresentationHeader();
        // then
        // LayoutBase's default implementation returns null, therefore we expect null here.
        assertNull(header, "Header should be whatever LayoutBase#getPresentationHeader() returns (null by default) when outputPatternAsHeader is false");
    }

    /**
     * Explicit test for the case where the pattern is non‑null and
     * {@code outputPatternAsHeader} is {@code true}.
     */
    @Test
    void whenOutputPatternAsHeaderTrue_andPatternSet_thenHeaderContainsPrefixAndPattern() {
        // given
        layout.setPattern("myPattern");
        layout.setOutputPatternAsHeader(true);
        // when
        String header = layout.getPresentationHeader();
        // then
        assertEquals("PREFIXmyPattern", header, "Header should be the prefix followed by the pattern when outputPatternAsHeader is true");
    }

    /**
     * Parameterized test that covers all combinations of
     * {@code outputPatternAsHeader} (true / false) and
     * {@code pattern} (non‑null / null). The expected result follows the
     * contract described in the JSON test cases.
     */
    @ParameterizedTest(name = "[{index}] outputPatternAsHeader={0}, pattern={1} → expected={2}")
    @CsvSource(value = { // true + non‑null pattern
    // true + null pattern
    // false + non‑null pattern
    "true, myPattern, PREFIXmyPattern", // false + null pattern
    "true, null, PREFIXnull", "false, myPattern, null", "false, null, null" }, nullValues = { "null" })
    void getPresentationHeader_variousCombinations(boolean outputPatternAsHeader, String pattern, String expected) {
        // given
        // pattern may be null
        layout.setPattern(pattern);
        layout.setOutputPatternAsHeader(outputPatternAsHeader);
        // when
        String header = layout.getPresentationHeader();
        // then
        if (expected == null) {
            assertNull(header, () -> "Expected null header when outputPatternAsHeader=" + outputPatternAsHeader);
        } else {
            assertEquals(expected, header, () -> "Header mismatch for outputPatternAsHeader=" + outputPatternAsHeader + " and pattern=" + pattern);
        }
    }
}
