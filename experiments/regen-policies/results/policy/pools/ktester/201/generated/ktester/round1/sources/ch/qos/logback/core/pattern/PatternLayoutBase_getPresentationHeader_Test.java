package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_getPresentationHeader_Test {

    /**
     * concrete instance used in the tests
     */
    private TestPatternLayout layout;

    /**
     * Concrete subclass that lets the test configure the prefix returned by
     * {@code getPresentationHeaderPrefix()} and optionally force an exception.
     */
//     private static class ConfigurablePatternLayout extends PatternLayoutBase<Object> {

        // default prefix
        private String prefix = "PREFIX-";

        // if non‑null, will be thrown
        private RuntimeException exceptionToThrow = null;

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // No converters needed for these tests.
            return new HashMap<>();
        }

        @Override
        public Map<String, Supplier<DynamicConverter>> getEffectiveConverterMap() {
            // Not used in the current tests.
            return getInstanceConverterMap();
        }

        @Override
        protected String getPresentationHeaderPrefix() {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return prefix;
        }

        /**
         * Helper to set the prefix used by the test.
         */
        void setPrefix(String prefix) {
            this.prefix = prefix;
        }

        /**
         * Helper to make the prefix method throw a given exception.
         */
        void setExceptionToThrow(RuntimeException ex) {
            this.exceptionToThrow = ex;
        }

        /**
         * Required abstract method from {@link PatternLayoutBase}.
         * The actual return type in the current Logback version is {@code Map<String,String>}.
         */
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }
    }

    /**
     * A minimal concrete subclass used only to satisfy the compiler.
     * It is not referenced by any test method.
     */
    @SuppressWarnings("unused")
//     private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            return new HashMap<>();
        }

        @Override
        public Map<String, Supplier<DynamicConverter>> getEffectiveConverterMap() {
            return getInstanceConverterMap();
        }

        @Override
        protected String getPresentationHeaderPrefix() {
            return "PREFIX-";
        }

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
//         layout = new ConfigurablePatternLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        layout = null;
    }

    /**
     * Data for the “outputPatternAsHeader = true” group
     */
    private static Stream<Arguments> provideTrueFlagCases() {
        return Stream.of(// non‑empty pattern
        Arguments.of("HEADER-: ", "abc", "HEADER-: abc"), // empty pattern
        Arguments.of("HEADER-: ", "", "HEADER-: "), // null pattern (String.valueOf(null) yields "null")
        Arguments.of("HEADER-: ", null, "HEADER-: null"));
    }

    /**
     * Data for the “outputPatternAsHeader = false (default header)” group
     */
    private static Stream<Arguments> provideFalseFlagCases() {
        return Stream.of(Arguments.of(false, "anyValue"), Arguments.of(false, null));
    }

//     @Test
//     void getPresentationHeader_whenOutputPatternAsHeaderTrue_returnsPrefixPlusPattern() {
//         // given
//         layout.setPattern("myPattern");
//         layout.setOutputPatternAsHeader(true);
//         layout.setPrefix("PREFIX-");
//         // when
//         String header = layout.getPresentationHeader();
//         // then
//         assertEquals("PREFIX-myPattern", header, "When outputPatternAsHeader is true the header should be the prefix followed by the pattern");
//     }

    @Test
    void getPresentationHeader_whenOutputPatternAsHeaderFalse_delegatesToSuper() {
        // given
        layout.setPattern("ignoredPattern");
        layout.setOutputPatternAsHeader(false);
        // when
        String header = layout.getPresentationHeader();
        // then
        // LayoutBase#getPresentationHeader() returns null by default in Logback.
        // The test asserts that the subclass correctly delegates to the super implementation.
        assertNull(header, "When outputPatternAsHeader is false the method should delegate to LayoutBase#getPresentationHeader()");
    }

//     @ParameterizedTest(name = "[{index}] prefix=''{0}'' pattern=''{1}'' → expected=''{2}''")
//     @MethodSource("provideTrueFlagCases")
//     void getPresentationHeader_outputPatternAsHeaderTrue_variousPatterns(String prefix, String pattern, String expected) {
//         // given
//         layout.setPrefix(prefix);
//         layout.setPattern(pattern);
//         layout.setOutputPatternAsHeader(true);
//         // when
//         String header = layout.getPresentationHeader();
//         // then
//         assertEquals(expected, header);
//     }

    @ParameterizedTest(name = "[{index}] outputPatternAsHeader={0}, pattern=''{1}'' → expected=null")
    @MethodSource("provideFalseFlagCases")
    void getPresentationHeader_outputPatternAsHeaderFalse_delegatesToSuper(boolean flag, String pattern) {
        // given
        layout.setOutputPatternAsHeader(flag);
        layout.setPattern(pattern);
        // when
        String header = layout.getPresentationHeader();
        // then
        assertNull(header);
    }

    /**
     * Flag toggling after pattern is set
     */
//     @Test
//     void getPresentationHeader_flagToggleAfterPatternSet() {
//         // Step 1 – flag false
//         layout.setPattern("xyz");
//         layout.setOutputPatternAsHeader(false);
//         assertNull(layout.getPresentationHeader(), "With flag false the header should be null even after pattern is set");
//         // Step 2 – flag true, same pattern
//         layout.setOutputPatternAsHeader(true);
//         layout.setPrefix("PREFIX-: ");
//         assertEquals("PREFIX-: xyz", layout.getPresentationHeader(), "After switching flag to true the header should be prefix+pattern");
//     }

    /**
     * Custom prefix that returns null
     */
//     @Test
//     void getPresentationHeader_prefixReturnsNull_patternNonNull() {
//         // prefix method will return null
//         layout.setPrefix(null);
//         layout.setPattern("abc");
//         layout.setOutputPatternAsHeader(true);
//         String header = layout.getPresentationHeader();
//         // String concatenation with a null left operand yields "null" + pattern
//         assertEquals("nullabc", header);
//     }

//     @Test
//     void getPresentationHeader_prefixReturnsNull_patternEmpty() {
//         layout.setPrefix(null);
//         layout.setPattern("");
//         layout.setOutputPatternAsHeader(true);
//         String header = layout.getPresentationHeader();
//         assertEquals("null", header);
//     }

    /**
     * Pattern containing only whitespace
     */
//     @Test
//     void getPresentationHeader_whitespacePatternPreserved() {
//         layout.setPrefix("PRE-");
//         // three spaces
//         layout.setPattern("   ");
//         layout.setOutputPatternAsHeader(true);
//         assertEquals("PRE-   ", layout.getPresentationHeader(), "Whitespace in the pattern must be preserved");
//     }

    /**
     * Pattern with special characters (newline and tab)
     */
//     @Test
//     void getPresentationHeader_specialCharactersInPattern() {
//         layout.setPrefix("X");
//         layout.setPattern("\n\t");
//         layout.setOutputPatternAsHeader(true);
//         assertEquals("X\n\t", layout.getPresentationHeader(), "Special characters should appear unchanged after concatenation");
//     }

    /**
     * Prefix method throws IllegalStateException
     */
//     @Test
//     void getPresentationHeader_prefixThrowsIllegalStateException() {
//         layout.setExceptionToThrow(new IllegalStateException("forced"));
//         layout.setPattern("any");
//         layout.setOutputPatternAsHeader(true);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> layout.getPresentationHeader(), "Exception from getPresentationHeaderPrefix() must propagate");
//         assertEquals("forced", ex.getMessage());
//     }

    /**
     * Prefix method throws NullPointerException (even when pattern is null)
     */
//     @Test
//     void getPresentationHeader_prefixThrowsNullPointerException() {
//         layout.setExceptionToThrow(new NullPointerException("forced NPE"));
//         layout.setPattern(null);
//         layout.setOutputPatternAsHeader(true);
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> layout.getPresentationHeader(), "Exception from getPresentationHeaderPrefix() must propagate even if pattern is null");
//         assertEquals("forced NPE", ex.getMessage());
//     }
}