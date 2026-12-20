package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_getPattern_Test {

    /**
     * Instance of the concrete test subclass created before each test.
     */
    private SimplePatternLayout layout;

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase} required
     * for testing. All abstract methods are stubbed with harmless defaults.
     */
    private static class SimplePatternLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            // For the purpose of these tests the effective map can be empty.
            return Collections.emptyMap();
        }

        @Override
        public Map<String, String> getInstanceConverterMap() {
            return instanceConverterMap;
        }

        @Override
        public String getPresentationHeader() {
            return "";
        }

        @Override
        protected String getPresentationHeaderPrefix() {
            return "";
        }

        @Override
        public boolean isOutputPatternAsHeader() {
            return false;
        }

        @Override
        protected void setContextForConverters(Converter<Object> head) {
            // No-op for the test subclass.
        }

        @Override
        public void setOutputPatternAsHeader(boolean outputPatternAsHeader) {
            // No-op for the test subclass.
        }

        @Override
        public void setPostCompileProcessor(PostCompileProcessor<Object> postCompileProcessor) {
            // No-op for the test subclass.
        }

        @Override
        public void start() {
            // No-op – we are not testing start() here.
        }

        @Override
        public String writeLoopOnConverters(Object event) {
            return "";
        }

        @Override
        public void setContext(Context context) {
            // No-op – not needed for getPattern() tests.
        }

        /**
         * {@link PatternLayoutBase} declares {@code doLayout(Object)} as abstract.
         * For the purposes of these tests we simply delegate to {@code writeLoopOnConverters},
         * which already returns an empty string.
         */
        @Override
        public String doLayout(Object event) {
            return writeLoopOnConverters(event);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new SimplePatternLayout();
    }

    /**
     * Supplies the arguments for {@link #getPattern_returnsPatternProvidedToSetPattern}.
     *
     * @return a stream of {@link Arguments} where the first element is the pattern
     *         passed to {@code setPattern} and the second element is the expected
     *         result from {@code getPattern()}.
     */
    private static Stream<Arguments> patternProvider() {
        return Stream.of(// Empty string pattern
        arguments("", ""), // Typical Logback pattern (already covered by a dedicated test,
        // but kept here for completeness)
        arguments("%d{HH:mm:ss.SSS} %-5level %logger - %msg%n", "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n"), // Explicit null – the implementation does not guard against null
        arguments(null, null), // Unicode characters and special symbols
        arguments("特殊字符!@#$%^&*()_+", "特殊字符!@#$%^&*()_+"));
    }

    /**
     * Verify that {@code getPattern()} returns {@code null} when the layout
     * has not been configured with a pattern.
     */
    @Test
    void getPattern_returnsNullWhenNotSet() {
        assertNull(layout.getPattern(), "Pattern should be null before any call to setPattern()");
    }

    /**
     * Verify that after calling {@code setPattern(String)} the same value
     * is returned by {@code getPattern()}.
     */
    @Test
    void getPattern_returnsValueSetViaSetPattern() {
        String expected = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        layout.setPattern(expected);
        assertEquals(expected, layout.getPattern(), "getPattern() should return the value previously set via setPattern()");
    }

    /**
     * Parameterized test covering a variety of pattern inputs:
     * <ul>
     *   <li>empty string</li>
     *   <li>typical conversion pattern</li>
     *   <li>explicit {@code null}</li>
     *   <li>Unicode and special characters</li>
     * </ul>
     * The test asserts that {@code getPattern()} returns exactly what was
     * supplied (or {@code null} when {@code null} was supplied).
     */
    @ParameterizedTest(name = "{index}: setPattern({0}) => getPattern() returns {1}")
    @MethodSource("patternProvider")
    void getPattern_returnsPatternProvidedToSetPattern(String inputPattern, String expected) {
        layout.setPattern(inputPattern);
        if (expected == null) {
            assertNull(layout.getPattern(), "When setPattern(null) is called, getPattern() must return null");
        } else {
            assertEquals(expected, layout.getPattern(), "getPattern() should return the exact pattern that was set");
        }
    }
}
