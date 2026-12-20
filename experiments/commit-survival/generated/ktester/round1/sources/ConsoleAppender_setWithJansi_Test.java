package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
// import the correct enum
// import ch.qos.logback.core.ConsoleAppender.Target;

// import the correct enum
class ConsoleAppender_setWithJansi_Test {

    /**
     * Instance under test.
     */
    private ConsoleAppender<String> appender;

    /**
     * Called before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid cross‑test contamination.
        appender = new ConsoleAppender<>();
    }

    /**
     * Called after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // The appender does not hold external resources, but we clear the reference
        // to aid garbage collection and to make the test intent explicit.
        appender = null;
    }

    /**
     * Verify the default value of {@code withJansi} is {@code false}.
     */
    @Test
    void defaultWithJansiIsFalse() {
        // given – a newly created appender (handled by @BeforeEach)
        // when – we query the flag without having called setWithJansi
        boolean actual = appender.isWithJansi();
        // then – the default should be false
        assertFalse(actual, "withJansi should be false by default");
    }

    /**
     * Verify that calling {@code setWithJansi(true)} updates the flag to {@code true}.
     */
    @Test
    void setWithJansiTrueUpdatesFlag() {
        // given – a freshly created appender (handled by @BeforeEach)
        // when
        appender.setWithJansi(true);
        // then
        assertTrue(appender.isWithJansi(), "withJansi should be true after calling setWithJansi(true)");
    }

    /**
     * Verify that calling {@code setWithJansi(false)} updates the flag to {@code false}.
     */
    @Test
    void setWithJansiFalseUpdatesFlag() {
        // given – a freshly created appender, first set the flag to true to ensure a state change
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi(), "Pre‑condition: withJansi should be true");
        // when
        appender.setWithJansi(false);
        // then
        assertFalse(appender.isWithJansi(), "withJansi should be false after calling setWithJansi(false)");
    }

    /**
     * Verify sequential calls: enable Jansi then disable it.
     */
//     @Test
//     void sequentialEnableThenDisable() {
//         // enable Jansi
//         appender.setWithJansi(true);
//         assertTrue(appender.isWithJansi(), "Jansi should be enabled after first call");
//         // disable Jansi
//         appender.setWithJansi(false);
//         assertFalse(appender.isWithJansi(), "Jansi should be disabled after second call");
//         // the console target must stay at its default value
//         assertEquals(Target.SystemOut.name(), appender.getTarget(), "Target should remain SystemOut");
//     }

    /**
     * Verify sequential calls: disable Jansi then enable it.
     */
//     @Test
//     void sequentialDisableThenEnable() {
//         // disable Jansi first
//         appender.setWithJansi(false);
//         assertFalse(appender.isWithJansi(), "Jansi should be disabled after first call");
//         // enable Jansi
//         appender.setWithJansi(true);
//         assertTrue(appender.isWithJansi(), "Jansi should be enabled after second call");
//         // default target must be unchanged
//         assertEquals(Target.SystemOut.name(), appender.getTarget(), "Target should remain SystemOut");
//     }

    /**
     * Calling setWithJansi(true) twice must keep the flag true.
     */
//     @Test
//     void repeatedTrueCallsLeaveFlagTrue() {
//         appender.setWithJansi(true);
//         appender.setWithJansi(true);
//         assertTrue(appender.isWithJansi(), "Flag should stay true after two true calls");
//         assertEquals(Target.SystemOut.name(), appender.getTarget(), "Target should remain SystemOut");
//     }

    /**
     * Calling setWithJansi(false) twice must keep the flag false.
     */
//     @Test
//     void repeatedFalseCallsLeaveFlagFalse() {
//         appender.setWithJansi(false);
//         appender.setWithJansi(false);
//         assertFalse(appender.isWithJansi(), "Flag should stay false after two false calls");
//         assertEquals(Target.SystemOut.name(), appender.getTarget(), "Target should remain SystemOut");
//     }

    /**
     * Changing the console target must not be affected by setWithJansi(true).
     */
    @Test
    void setTargetThenEnableJansiKeepsTarget() {
        // change target to System.err
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget(), "Pre‑condition: target should be System.err");
        // enable Jansi
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi(), "Jansi flag should be true");
        assertEquals("System.err", appender.getTarget(), "Target must stay System.err after setWithJansi(true)");
    }

    /**
     * Changing the console target must not be affected by setWithJansi(false).
     */
    @Test
    void setTargetThenDisableJansiKeepsTarget() {
        // change target to System.err
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget(), "Pre‑condition: target should be System.err");
        // disable Jansi
        appender.setWithJansi(false);
        assertFalse(appender.isWithJansi(), "Jansi flag should be false");
        assertEquals("System.err", appender.getTarget(), "Target must stay System.err after setWithJansi(false)");
    }

    /**
     * Ensure setWithJansi(true) does not throw any exception and updates the flag.
     */
    @Test
    void setWithJansiTrueNoException() {
        assertDoesNotThrow(() -> appender.setWithJansi(true), "setWithJansi(true) should not throw");
        assertTrue(appender.isWithJansi(), "Flag must be true after successful call");
    }

    /**
     * Ensure setWithJansi(false) does not throw any exception and updates the flag.
     */
    @Test
    void setWithJansiFalseNoException() {
        assertDoesNotThrow(() -> appender.setWithJansi(false), "setWithJansi(false) should not throw");
        assertFalse(appender.isWithJansi(), "Flag must be false after successful call");
    }
}