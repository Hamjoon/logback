package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getSuffixPattern_Test {

    private TestSyslogAppender appender;

    /**
     * Concrete test implementation of the abstract {@code SyslogAppenderBase}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
            // Not needed for the current tests
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            // Not needed for the current tests
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Not needed for the current tests
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSyslogAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the garbage collector in larger suites.
        appender = null;
    }

    @Test
    void getSuffixPattern_returnsNullWhenNotSet() {
        // Given: a newly created appender with no suffix pattern configured.
        // When: the getter is invoked.
        String result = appender.getSuffixPattern();
        // Then: it should return null.
        assertNull(result, "Expected suffixPattern to be null when not configured");
    }

    @Test
    void getSuffixPattern_returnsValueSetViaSetter() {
        // Given: a specific suffix pattern.
        final String expected = "%msg%n";
        appender.setSuffixPattern(expected);
        // When: the getter is called.
        String actual = appender.getSuffixPattern();
        // Then: the returned value matches what was set.
        assertEquals(expected, actual, "The suffixPattern getter should return the value set by the setter");
    }

    /**
     * Parameterized test that checks the getter returns the exact value supplied to the setter
     * for a variety of typical and edge‑case patterns.
     *
     * @param pattern a suffix pattern to be set and then retrieved
     */
    @ParameterizedTest
    @ValueSource(strings = { // simple pattern
    "%msg%n", // more complex pattern
    "%date %-5level %logger{36} - %msg%n", // spaces should be preserved
    "   leading and trailing spaces   ", // empty string – should be returned as‑is
    "" })
    void getSuffixPattern_returnsExactPatternProvided(String pattern) {
        // Given: the appender with a specific pattern.
        appender.setSuffixPattern(pattern);
        // When: retrieving the pattern.
        String retrieved = appender.getSuffixPattern();
        // Then: the retrieved value must be exactly the same object content.
        assertEquals(pattern, retrieved, () -> "Getter should return the exact pattern that was set. Expected: [" + pattern + "]");
    }

    /**
     * Verifies that explicitly setting {@code null} results in a {@code null}
     * return value from the getter. This mirrors the default‑state behaviour
     * and ensures the setter does not transform a {@code null} input.
     */
    @ParameterizedTest
    // supplies {@code null} and {@code ""}
    @NullAndEmptySource
    void getSuffixPattern_handlesNullAndEmptyInput(String pattern) {
        // Given: set the suffix pattern to the supplied value (null or empty).
        appender.setSuffixPattern(pattern);
        // When: retrieving it.
        String result = appender.getSuffixPattern();
        // Then: the result should be exactly the same as the input.
        assertEquals(pattern, result, () -> "Getter should return the same value that was set, even if it is null or empty.");
    }
}