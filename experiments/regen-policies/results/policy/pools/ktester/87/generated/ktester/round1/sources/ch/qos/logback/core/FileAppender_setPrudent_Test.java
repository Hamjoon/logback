package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FileAppender_setPrudent_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private FileAppender<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new appender before each test to avoid state leakage.
        appender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test in case start() was called
        // by future tests that extend this suite.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    @DisplayName("setPrudent(true) should make isPrudent() return true")
    void setPrudentTrue() {
        // given
        // (appender already created in @BeforeEach)
        // when
        appender.setPrudent(true);
        // then
        assertTrue(appender.isPrudent(), "After calling setPrudent(true) the appender should report prudent mode enabled");
    }

    @Test
    @DisplayName("setPrudent(false) should make isPrudent() return false")
    void setPrudentFalse() {
        // given
        // (appender already created in @BeforeEach)
        // when
        appender.setPrudent(false);
        // then
        assertFalse(appender.isPrudent(), "After calling setPrudent(false) the appender should report prudent mode disabled");
    }

    @Test
    @DisplayName("Default prudent flag should be false")
    void defaultPrudentFlagIsFalse() {
        // No interaction with the appender yet.
        assertFalse(appender.isPrudent(), "A newly instantiated FileAppender must have prudent mode disabled by default");
    }

    /**
     * Parameterized test covering the two basic scenarios:
     *   - setPrudent(true)  → isPrudent() returns true
     *   - setPrudent(false) → isPrudent() returns false
     *
     * The {@code expected} column mirrors the expected boolean result.
     */
    @ParameterizedTest(name = "setPrudent({0}) → isPrudent() == {1}")
    @CsvSource({ "true, true", "false, false" })
    @DisplayName("setPrudent should correctly toggle the prudent flag")
    void setPrudentTogglesFlag(boolean input, boolean expected) {
        // when
        appender.setPrudent(input);
        // then
        assertEquals(expected, appender.isPrudent(), () -> "After setPrudent(" + input + ") the prudent flag should be " + expected);
    }

    /**
     * Verify that {@code setPrudent} does not affect the {@code append} flag.
     * The test performs the following steps:
     * <ol>
     *   <li>Enable prudent mode.</li>
     *   <li>Change the append flag to {@code false}.</li>
     *   <li>Assert that both getters reflect the independent values.</li>
     * </ol>
     */
    @Test
    @DisplayName("setPrudent(true) does not interfere with append flag")
    void setPrudentDoesNotAffectAppend() {
        // given: prudent = true
        appender.setPrudent(true);
        // and: change append flag
        appender.setAppend(false);
        // then: both flags retain their respective values
        assertTrue(appender.isPrudent(), "Prudent flag should remain true after setting append to false");
        assertFalse(appender.isAppend(), "Append flag should reflect the value set via setAppend(false)");
    }
}
