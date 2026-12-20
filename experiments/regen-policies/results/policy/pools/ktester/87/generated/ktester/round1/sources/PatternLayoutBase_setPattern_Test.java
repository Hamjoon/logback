package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_setPattern_Test {

    private TestPatternLayout layout;

    /**
     * Concrete test implementation of the abstract {@link PatternLayoutBase}.
     * Only the minimal abstract contract is fulfilled – the actual layout
     * logic is irrelevant for the {@code setPattern} tests.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No converters are needed for these tests.
            return Collections.emptyMap();
        }

        @Override
        public void start() {
            // No start‑up logic required for the simple tests.
        }

        /**
         * Minimal implementation of the abstract {@code doLayout} method.
         * The tests never invoke this method, so returning an empty string
         * is sufficient.
         */
        @Override
        public String doLayout(Object event) {
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh layout for each test to avoid state leakage.
        layout = new TestPatternLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and makes the test
        // intentions explicit.
        layout = null;
    }

    /**
     * Supplies the test data for {@link #setPatternBehaviour(String, String)}.
     *
     * @return a stream of arguments: pattern value and a human‑readable description
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideSetPatternCases() {
        return Stream.of(// Typical non‑empty pattern
        org.junit.jupiter.params.provider.Arguments.of("%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n", "Typical non‑empty pattern"), // Empty string
        org.junit.jupiter.params.provider.Arguments.of("", "Empty pattern string"), // Null value
        org.junit.jupiter.params.provider.Arguments.of(null, "Null pattern"));
    }

    @Test
    @DisplayName("setPattern should store the supplied pattern")
    void setPatternStoresPattern() {
        // GIVEN
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        // WHEN
        layout.setPattern(expectedPattern);
        // THEN
        assertEquals(expectedPattern, layout.getPattern(), "The pattern returned by getPattern() should match the value set via setPattern()");
    }

    @Test
    @DisplayName("setPattern should accept null values")
    void setPatternAcceptsNull() {
        // GIVEN
        String nullPattern = null;
        // WHEN
        layout.setPattern(nullPattern);
        // THEN
        assertNull(layout.getPattern(), "When a null pattern is set, getPattern() should return null");
    }

    /**
     * Parameterized test that covers the three scenarios described in the
     * supplied JSON test cases:
     * <ul>
     *   <li>Typical non‑empty pattern string.</li>
     *   <li>Empty string.</li>
     *   <li>Null value.</li>
     * </ul>
     *
     * @param pattern the value passed to {@code setPattern}
     * @param description a short description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] setPattern({0}) – {1}")
    @MethodSource("provideSetPatternCases")
    void setPatternBehaviour(String pattern, String description) {
        // WHEN: set the pattern on the layout
        layout.setPattern(pattern);
        // THEN: getPattern should return exactly what was supplied
        if (pattern == null) {
            assertNull(layout.getPattern(), "When a null pattern is set, getPattern() should return null");
        } else {
            assertEquals(pattern, layout.getPattern(), "getPattern() should return the same string that was passed to setPattern()");
        }
    }
}
