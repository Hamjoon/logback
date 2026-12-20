package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class HTMLLayoutBase_getPattern_Test {

    private TestHTMLLayout layout;

    /**
     * Concrete implementation of {@link HTMLLayoutBase} for testing purposes.
     * Only the abstract {@code doLayout} method is implemented with a simple stub,
     * because the tests focus solely on {@code getPattern()} / {@code setPattern()}.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // No default converters are needed for the getPattern() tests.
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            // Stub implementation – the layout content is irrelevant for these tests.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestHTMLLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference; not strictly necessary but keeps the pattern consistent.
        layout = null;
    }

    /**
     * Supplies test data for {@link #getPatternReturnsExpectedValue(String, String, String)}.
     *
     * @return a stream of arguments: input pattern, expected result, description
     */
    private static Stream<Arguments> patternProvider() {
        return Stream.of(// Empty string case
        Arguments.of("", "", "After calling setPattern(\"\") the pattern should be an empty string, not null."), // Typical conversion pattern case
        Arguments.of("%d{HH:mm:ss.SSS} %-5level [%thread] %logger{36} - %msg%n", "%d{HH:mm:ss.SSS} %-5level [%thread] %logger{36} - %msg%n", "Typical conversion pattern should be returned unchanged."), // Null after explicit setPattern(null)
        Arguments.of(null, null, "Calling setPattern(null) should reset the internal pattern to null."));
    }

    @Test
    void getPatternReturnsNullWhenNotSet() {
        // Given: a freshly created layout (pattern not set)
        // When: retrieving the pattern
        String result = layout.getPattern();
        // Then: the result should be null
        assertNull(result, "Pattern should be null before it is set");
    }

    @Test
    void getPatternReturnsValueAfterSetPattern() {
        // Given: a pattern string
        String expectedPattern = "%msg %level %logger";
        layout.setPattern(expectedPattern);
        // When: retrieving the pattern
        String actualPattern = layout.getPattern();
        // Then: the retrieved pattern matches the one that was set
        assertEquals(expectedPattern, actualPattern, "getPattern() should return the pattern that was set via setPattern()");
    }

    /**
     * Parameterized test covering the remaining three scenarios:
     * <ul>
     *   <li>empty string pattern</li>
     *   <li>typical conversion pattern</li>
     *   <li>null pattern after explicit call</li>
     * </ul>
     *
     * @param inputPattern   the value passed to {@code setPattern}
     * @param expectedResult the expected value returned by {@code getPattern}
     * @param description    a short description for readability
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("patternProvider")
    void getPatternReturnsExpectedValue(String inputPattern, String expectedResult, String description) {
        // Given: a layout with a specific pattern set (could be null or empty)
        layout.setPattern(inputPattern);
        // When: retrieving the pattern
        String actual = layout.getPattern();
        // Then: the retrieved value matches the expectation
        assertEquals(expectedResult, actual, () -> "Expected getPattern() to return " + (expectedResult == null ? "null" : "\"" + expectedResult + "\"") + " after setPattern(" + (inputPattern == null ? "null" : "\"" + inputPattern + "\"") + "). " + description);
    }
}
