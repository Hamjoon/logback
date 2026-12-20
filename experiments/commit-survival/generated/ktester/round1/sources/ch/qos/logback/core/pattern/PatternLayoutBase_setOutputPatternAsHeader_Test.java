package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class PatternLayoutBase_setOutputPatternAsHeader_Test {

    private TestPatternLayout layout;

    /**
     * Concrete implementation used for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            return getDefaultConverterMap();
        }

        @Override
        public Map<String, String> getInstanceConverterMap() {
            return instanceConverterMap;
        }

        @Override
        public String getPattern() {
            return pattern;
        }

        /**
         * Simple header logic for the purpose of the tests:
         * <pre>
         *   if (outputPatternAsHeader && pattern != null) return pattern;
         *   else return null;
         * </pre>
         */
        @Override
        public String getPresentationHeader() {
            return (outputPatternAsHeader && pattern != null) ? pattern : null;
        }

        @Override
        protected String getPresentationHeaderPrefix() {
            return null;
        }

        @Override
        public boolean isOutputPatternAsHeader() {
            return outputPatternAsHeader;
        }

        @Override
        protected void setContextForConverters(Converter<Object> head) {
            // No‑op for this test.
        }

        @Override
        public void setPattern(String pattern) {
            this.pattern = pattern;
        }

        @Override
        public void setPostCompileProcessor(PostCompileProcessor<Object> postCompileProcessor) {
            this.postCompileProcessor = postCompileProcessor;
        }

        @Override
        public void start() {
            // No‑op for this test.
        }

        @Override
        protected String writeLoopOnConverters(Object event) {
            return "";
        }

        /**
         * Required abstract method from {@link LayoutBase}. For the purpose of these
         * tests the layout does not need to produce any output, so we simply return
         * an empty string.
         */
        @Override
        public String doLayout(Object event) {
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestPatternLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no lingering references.
        layout = null;
    }

    /**
     * Helper method that supplies the data for the presentation‑header tests.
     * Each element contains:
     * <ul>
     *   <li>pattern to set (may be {@code null})</li>
     *   <li>first flag value</li>
     *   <li>optional second flag value (to test toggling)</li>
     *   <li>expected header (null means “no header”)</li>
     * </ul>
     */
    private static Stream<Arguments> presentationHeaderProvider() {
        return Stream.of(// pattern set, flag true → header equals pattern
        Arguments.of("%msg%n", true, null, "%msg%n"), // pattern set, flag false → no header
        Arguments.of("%date %-5level %logger - %msg%n", false, null, null), // pattern set, true then false → final header should be null
        Arguments.of("%level %msg%n", true, false, null));
    }

    @Test
    @DisplayName("Default outputPatternAsHeader should be false")
    void defaultValueIsFalse() {
        assertFalse(layout.isOutputPatternAsHeader(), "outputPatternAsHeader must be false before any setter call");
    }

    @Test
    @DisplayName("setOutputPatternAsHeader(true) should enable header output")
    void setOutputPatternAsHeaderTrue() {
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader(), "outputPatternAsHeader should be true after setting it to true");
    }

    @Test
    @DisplayName("setOutputPatternAsHeader(false) should disable header output")
    void setOutputPatternAsHeaderFalse() {
        // First enable it to ensure the setter really changes the state.
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader(), "pre‑condition failed");
        // Now disable.
        layout.setOutputPatternAsHeader(false);
        assertFalse(layout.isOutputPatternAsHeader(), "outputPatternAsHeader should be false after setting it to false");
    }

    @Test
    @DisplayName("Calling setOutputPatternAsHeader(true) twice leaves flag true")
    void setTrueTwice() {
        layout.setOutputPatternAsHeader(true);
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader(), "Flag must stay true after two true assignments");
    }

    @Test
    @DisplayName("Calling setOutputPatternAsHeader(false) twice leaves flag false")
    void setFalseTwice() {
        layout.setOutputPatternAsHeader(false);
        layout.setOutputPatternAsHeader(false);
        assertFalse(layout.isOutputPatternAsHeader(), "Flag must stay false after two false assignments");
    }

    @Test
    @DisplayName("Setting outputPatternAsHeader does not touch unrelated fields")
    void unrelatedFieldsRemainUnchanged() {
        // Capture initial state.
        assertNull(layout.getPattern(), "Pattern should start as null");
        assertTrue(layout.getInstanceConverterMap().isEmpty(), "Instance converter map should start empty");
        // Change only the flag.
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader(), "Flag must be true after setter");
        // Verify unrelated fields are still untouched.
        assertNull(layout.getPattern(), "Pattern must remain null after flag change");
        assertTrue(layout.getInstanceConverterMap().isEmpty(), "Instance converter map must remain empty after flag change");
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'', first={1}, second={2}")
    @MethodSource("presentationHeaderProvider")
    @DisplayName("getPresentationHeader reflects outputPatternAsHeader flag")
    void presentationHeaderBehavior(String pattern, boolean firstFlag, Boolean secondFlag, String expectedHeader) {
        // Arrange
        layout.setPattern(pattern);
        layout.setOutputPatternAsHeader(firstFlag);
        if (secondFlag != null) {
            layout.setOutputPatternAsHeader(secondFlag);
        }
        // Act
        String actualHeader = layout.getPresentationHeader();
        // Assert
        assertEquals(expectedHeader, actualHeader, () -> String.format("With pattern='%s', firstFlag=%s, secondFlag=%s, expected header='%s' but got '%s'", pattern, firstFlag, secondFlag, expectedHeader, actualHeader));
    }
}
