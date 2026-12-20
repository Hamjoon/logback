package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_getFileNamePattern_Test {

    private TestRollingPolicy policy;

    /**
     * Simple concrete subclass used only for exercising the base class logic.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        @Override
        public void start() {
            /* no‑op */
        }

        @Override
        public void stop() {
            /* no‑op */
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public String getActiveFileName() {
            // The concrete value is irrelevant for these tests.
            return null;
        }

        /**
         * {@link RollingPolicy} requires an implementation of {@code rollover()}.
         * For the purpose of the unit tests a no‑op implementation is sufficient.
         */
        @Override
        public void rollover() {
            /* no‑op */
        }
    }

    /**
     * Simple holder for a single test case. Using a dedicated class makes the
     * {@code @MethodSource} signature clean and allows us to attach a description
     * for each case.
     */
    private static class PatternTestCase {

        final String input;

        final String expected;

        final String description;

        PatternTestCase(String input, String expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            // JUnit5 uses this for the test name when no explicit name is given.
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        policy = new TestRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the instance will be garbage‑collected.
        policy = null;
    }

    /**
     * Provides test data extracted from the JSON specification.
     *
     * @return a stream of {@link PatternTestCase} instances
     */
    private static Stream<PatternTestCase> patternProvider() {
        return Stream.of(// Empty string case
        new PatternTestCase("", "", "Setting an empty string should be reflected verbatim."), // Windows path with compression suffix
        new PatternTestCase("C:\\logs\\app-%i.log.gz", "C:\\logs\\app-%i.log.gz", "Windows path with compression suffix must be returned unchanged."));
    }

    @Test
    @DisplayName("getFileNamePattern() returns null before any pattern is set")
    void returnsNullWhenNotSet() {
        assertNull(policy.getFileNamePattern(), "Expected fileNamePatternStr to be null before a pattern is configured");
    }

    @Test
    @DisplayName("setFileNamePattern(String) followed by getFileNamePattern() returns the same value")
    void setAndGetFileNamePattern() {
        String expectedPattern = "logs/app-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(expectedPattern);
        assertEquals(expectedPattern, policy.getFileNamePattern(), "getFileNamePattern() should return the pattern that was set via setFileNamePattern()");
    }

    @Test
    @DisplayName("setFileNamePattern(null) results in getFileNamePattern() returning null")
    void setNullFileNamePattern() {
        policy.setFileNamePattern(null);
        assertNull(policy.getFileNamePattern(), "Setting a null pattern should make getFileNamePattern() return null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("patternProvider")
    @DisplayName("setFileNamePattern(String) with various inputs returns the exact same string")
    void setAndGetVariousFileNamePatterns(PatternTestCase tc) {
        // Act
        policy.setFileNamePattern(tc.input);
        // Assert
        assertEquals(tc.expected, policy.getFileNamePattern(), "The getter should return exactly what was set via setFileNamePattern()");
    }
}
