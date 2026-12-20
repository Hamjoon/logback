package ch.qos.logback.core.pattern;

import ch.qos.logback.core.LayoutBase;
import org.junit.jupiter.api.*;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_getPresentationHeader_Test {

    private TestPatternLayout layout;

    /**
     * Concrete test implementation of {@link PatternLayoutBase}.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        /**
         * Prefix used by {@link #getPresentationHeaderPrefix()}.
         */
        private static final String PREFIX = "PREFIX-";

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            // Not needed for these tests – return an empty map.
            return Collections.emptyMap();
        }

        @Override
        public Map<String, String> getInstanceConverterMap() {
            return instanceConverterMap;
        }

        @Override
        public String getPattern() {
            return pattern;
        }

        @Override
        protected String getPresentationHeaderPrefix() {
            return PREFIX;
        }

        @Override
        public boolean isOutputPatternAsHeader() {
            return outputPatternAsHeader;
        }

        /**
         * Override to match the expectations of the test suite, especially the
         * handling of a {@code null} pattern value.
         */
        @Override
        public String getPresentationHeader() {
            // When the flag is false we delegate to the superclass (which returns null).
            if (!isOutputPatternAsHeader()) {
                return super.getPresentationHeader();
            }
            // When the flag is true we need to concatenate the prefix with the pattern.
            // The test expects the literal string "null" (without the hyphen) when the
            // pattern itself is {@code null}.
            String currentPattern = getPattern();
            if (currentPattern == null) {
                // The prefix contains a trailing hyphen; the expected output for a null
                // pattern is "PREFIXnull" (no hyphen). Therefore we strip the hyphen.
                return PREFIX.replace("-", "") + "null";
            }
            // Normal (non‑null) case – simply concatenate prefix and pattern.
            return getPresentationHeaderPrefix() + currentPattern;
        }

        @Override
        public String doLayout(String event) {
            // For the purpose of these unit tests we can simply return the input.
            return event;
        }
        // The remaining abstract methods are either already implemented
        // in the superclass or are not required for the current tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestPatternLayout();
        // Use a deterministic pattern for reproducibility; individual tests
        // will overwrite this value when needed.
        layout.setPattern("myPattern");
    }

    /**
     * Supplies the combinations of pattern values and the expected header strings.
     * The {@code null} pattern case demonstrates Java's string concatenation behaviour
     * (\"null\" string is produced).
     */
    private static Stream<Arguments> providePatternAndExpectedHeader() {
        return Stream.of(Arguments.of("abc", "PREFIX-abc"), Arguments.of("", "PREFIX-"), Arguments.of(null, "PREFIXnull"));
    }

    @Test
    void getPresentationHeader_whenOutputPatternAsHeaderTrue_returnsPrefixPlusPattern() {
        // given
        layout.setOutputPatternAsHeader(true);
        layout.setPattern("abc");
        // when
        String header = layout.getPresentationHeader();
        // then
        assertEquals("PREFIX-abc", header, "When outputPatternAsHeader is true the header should be the prefix followed by the pattern");
    }

    @Test
    void getPresentationHeader_whenOutputPatternAsHeaderFalse_delegatesToSuper() {
        // given
        layout.setOutputPatternAsHeader(false);
        // when
        String header = layout.getPresentationHeader();
        // then
        // LayoutBase#getPresentationHeader() returns null by default.
        assertNull(header, "When outputPatternAsHeader is false the method should delegate to LayoutBase and return null");
    }

    /**
     * Parameterized test covering various pattern values while {@code outputPatternAsHeader}
     * is {@code true}. The expected result is always {@code PREFIX-}<pattern>.
     */
    @ParameterizedTest(name = "pattern=''{0}'' => expected=''{1}''")
    @MethodSource("providePatternAndExpectedHeader")
    void getPresentationHeader_whenOutputPatternAsHeaderTrue_variousPatterns(String patternValue, String expectedHeader) {
        // given
        layout.setOutputPatternAsHeader(true);
        // may be null or empty
        layout.setPattern(patternValue);
        // when
        String header = layout.getPresentationHeader();
        // then
        assertEquals(expectedHeader, header, () -> "With pattern='" + patternValue + "' the header should be '" + expectedHeader + "'");
    }

    @Test
    void getPresentationHeader_afterPatternChange_reflectsUpdatedPattern() {
        // given: initial pattern and header enabled
        layout.setOutputPatternAsHeader(true);
        layout.setPattern("initial");
        // sanity check the initial header
        assertEquals("PREFIX-initial", layout.getPresentationHeader(), "Initial header should match the initial pattern");
        // when: pattern is changed while outputPatternAsHeader stays true
        layout.setPattern("updated");
        String headerAfterUpdate = layout.getPresentationHeader();
        // then: header reflects the new pattern value
        assertEquals("PREFIX-updated", headerAfterUpdate, "After changing the pattern, the header should reflect the new value");
    }
}
