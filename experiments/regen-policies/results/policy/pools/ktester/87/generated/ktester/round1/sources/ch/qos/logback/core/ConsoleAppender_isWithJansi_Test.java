package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ConsoleAppender_isWithJansi_Test {

    /**
     * Instance under test.
     */
    private ConsoleAppender<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test to avoid state leakage.
        appender = new ConsoleAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly necessary but keeps the pattern clear.
        appender = null;
    }

    @Test
    @DisplayName("Default withJansi flag should be false")
    void defaultWithJansiIsFalse() {
        // Given: a newly constructed ConsoleAppender (handled in @BeforeEach)
        // When: we query the flag
        boolean result = appender.isWithJansi();
        // Then: the default must be false
        assertFalse(result, "ConsoleAppender should have withJansi=false by default");
    }

    @Test
    @DisplayName("Setter should correctly update the withJansi flag")
    void setWithJansiUpdatesFlag() {
        // Given: a newly constructed ConsoleAppender (handled in @BeforeEach)
        // When: we enable Jansi
        appender.setWithJansi(true);
        boolean afterEnable = appender.isWithJansi();
        // Then: the flag must reflect the change
        assertTrue(afterEnable, "ConsoleAppender should report withJansi=true after setting it to true");
        // When: we disable Jansi again
        appender.setWithJansi(false);
        boolean afterDisable = appender.isWithJansi();
        // Then: the flag must be false again
        assertFalse(afterDisable, "ConsoleAppender should report withJansi=false after setting it back to false");
    }

    @Test
    @DisplayName("Repeated true setting leaves flag true")
    void repeatedSetWithJansiTrue() {
        // Call setWithJansi(true) multiple times
        appender.setWithJansi(true);
        appender.setWithJansi(true);
        appender.setWithJansi(true);
        // The flag must still be true
        assertTrue(appender.isWithJansi(), "Repeated calls to setWithJansi(true) should keep the flag true");
    }

    @Test
    @DisplayName("Changing target does not affect withJansi flag")
    void targetChangeDoesNotAffectWithJansi() {
        // Set the flag to true first
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi(), "Pre‑condition: flag should be true before changing target");
        // Change the console target
        appender.setTarget("SystemErr");
        // The flag must remain true
        assertTrue(appender.isWithJansi(), "Changing the console target must not modify the withJansi flag");
    }

    @Test
    @DisplayName("start() does not reset a true withJansi flag")
    void startDoesNotResetTrueFlag() {
        // Set flag to true
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi(), "Pre‑condition: flag should be true before start()");
        // Invoke start()
        appender.start();
        // Flag must still be true
        assertTrue(appender.isWithJansi(), "start() should not reset the withJansi flag when it is true");
    }

    @Test
    @DisplayName("start() does not change a false withJansi flag")
    void startDoesNotChangeFalseFlag() {
        // Ensure flag is false (default)
        assertFalse(appender.isWithJansi(), "Pre‑condition: flag should be false before start()");
        // Invoke start()
        appender.start();
        // Flag must still be false
        assertFalse(appender.isWithJansi(), "start() should not reset the withJansi flag when it is false");
    }
}
