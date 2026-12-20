package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_isImmediateFlush_Test {

    private OutputStreamAppender<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        appender = new OutputStreamAppender<>();
    }

    @Test
    void defaultImmediateFlush_isTrue() {
        // The field `immediateFlush` defaults to true
        assertTrue(appender.isImmediateFlush(), "isImmediateFlush() should return true by default");
    }

    @Test
    void setImmediateFlush_toFalse_returnsFalse() {
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush(), "isImmediateFlush() should return false after setting to false");
    }

    @Test
    void setImmediateFlush_toTrue_returnsTrue() {
        // First change the value to false to ensure the setter really updates the field
        appender.setImmediateFlush(false);
        // Then set it back to true
        appender.setImmediateFlush(true);
        assertTrue(appender.isImmediateFlush(), "isImmediateFlush() should return true after setting to true");
    }

    /**
     * Parameterized version of the above three scenarios. The CSV data contains
     * the value to set via {@code setImmediateFlush} and the expected result of
     * {@code isImmediateFlush()}.
     *
     * <p>This test demonstrates a concise way to cover multiple input / expected
     * pairs while keeping the test logic in a single method.</p>
     */
    @ParameterizedTest(name = "[{index}] setImmediateFlush({0}) => isImmediateFlush() == {1}")
    @CsvSource({ // default case – no setter call, expected true
    "'DEFAULT', true", // explicit false
    "false, false", // explicit true
    "true, true" })
    void parameterizedImmediateFlushBehavior(String input, boolean expected) throws Exception {
        // Reset to a known state before each sub‑scenario
        appender = new OutputStreamAppender<>();
        if (!"DEFAULT".equals(input)) {
            // Convert the CSV string to a boolean and invoke the setter
            boolean flag = Boolean.parseBoolean(input);
            appender.setImmediateFlush(flag);
        }
        // Verify the getter reflects the expected state
        assertEquals(expected, appender.isImmediateFlush(), () -> String.format("After input='%s', expected isImmediateFlush()=%s", input, expected));
    }
}