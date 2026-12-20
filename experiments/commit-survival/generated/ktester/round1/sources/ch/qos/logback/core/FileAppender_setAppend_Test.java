package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FileAppender_setAppend_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private FileAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // FileAppender has a no‑arg constructor; we can use any generic type.
        appender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources
        // that might have been allocated if the test (or future extensions) call
        // start().
        appender.stop();
    }

    @Test
    @DisplayName("Default value of append flag is true")
    void defaultAppendIsTrue() {
        // The FileAppender constructor sets append to true.
        assertTrue(appender.isAppend(), "FileAppender should be in append mode by default");
    }

    @Test
    @DisplayName("setAppend(false) disables append mode")
    void setAppendFalseChangesState() {
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "After setAppend(false) the appender should not be in append mode");
    }

    @Test
    @DisplayName("setAppend(true) re‑enables append mode after it was disabled")
    void setAppendTrueAfterFalse() {
        // Disable first
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "Append should be disabled after setAppend(false)");
        // Re‑enable
        appender.setAppend(true);
        assertTrue(appender.isAppend(), "Append should be enabled after setAppend(true)");
    }

    @Test
    @DisplayName("setAppend(false) before start() persists after start()")
    void setAppendFalseBeforeStartPersists() throws Exception {
        appender.setAppend(false);
        // No file configured – start() should be a no‑op regarding I/O.
        appender.start();
        assertFalse(appender.isAppend(), "Append flag set to false before start() must remain false after start()");
    }

    @Test
    @DisplayName("setAppend(true) before start() persists after start()")
    void setAppendTrueBeforeStartPersists() throws Exception {
        appender.setAppend(true);
        appender.start();
        assertTrue(appender.isAppend(), "Append flag set to true before start() must remain true after start()");
    }

    @Test
    @DisplayName("setAppend(false) on a started appender updates the flag")
    void setAppendFalseAfterStart() throws Exception {
        // Start the appender first (no file configured).
        appender.start();
        // Change flag after start.
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "Calling setAppend(false) on a started appender must update the flag");
    }

    @Test
    @DisplayName("setAppend(true) on a started appender updates the flag")
    void setAppendTrueAfterStart() throws Exception {
        appender.start();
        appender.setAppend(true);
        assertTrue(appender.isAppend(), "Calling setAppend(true) on a started appender must update the flag");
    }

    @Test
    @DisplayName("append flag survives stop() and start()")
    void appendFlagSurvivesRestart() throws Exception {
        appender.start();
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "Flag should be false before stop()");
        appender.stop();
        // restart
        appender.start();
        assertFalse(appender.isAppend(), "Append flag set to false before stop() must still be false after restart");
    }

    @Test
    @DisplayName("append flag and prudent flag are independent")
    void appendAndPrudentIndependent() {
        // Enable prudent mode first.
        appender.setPrudent(true);
        assertTrue(appender.isPrudent(), "Prudent mode should be enabled");
        // Now change append flag.
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "Append flag should be false after setAppend(false) even when prudent is true");
    }

    @ParameterizedTest(name = "Sequence {index}: final append = {2}")
    @CsvSource({ // format: first,second,third,expectedFinal
    "false,true,false,false", "true,false,true,true", "false,true,true,true" })
    @DisplayName("Multiple successive setAppend calls leave the last value")
    void multipleToggles(boolean first, boolean second, boolean third, boolean expectedFinal) {
        appender.setAppend(first);
        appender.setAppend(second);
        appender.setAppend(third);
        assertEquals(expectedFinal, appender.isAppend(), "After a sequence of toggles the final state must match the last call");
    }

    @Test
    @DisplayName("setAppend(false) on a brand‑new appender does not throw")
    void setAppendWithoutFileConfigured() {
        // No file has been set; just invoke the setter.
        assertDoesNotThrow(() -> appender.setAppend(false), "Calling setAppend on an appender without a file should not throw");
        assertFalse(appender.isAppend(), "Flag must be stored correctly even when no file is configured");
    }
}