package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.FileSize;

class FileAppender_isPrudent_Test {

    /**
     * Instance of the class under test, created fresh for each test method.
     */
    private FileAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a new appender before each test to guarantee isolation.
        appender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources
        // that might have been allocated during the test (e.g., file handles).
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    @DisplayName("Default prudent flag should be false")
    void defaultPrudentIsFalse() {
        // given – a freshly constructed FileAppender (handled by @BeforeEach)
        // when
        boolean prudent = appender.isPrudent();
        // then
        assertFalse(prudent, "A newly created FileAppender should not be prudent by default");
    }

    @Test
    @DisplayName("Setting prudent flag to true should be reflected by isPrudent()")
    void setPrudentTrue() {
        // given
        appender.setPrudent(true);
        // when
        boolean prudent = appender.isPrudent();
        // then
        assertTrue(prudent, "After calling setPrudent(true), isPrudent() must return true");
    }

    @Test
    @DisplayName("Setting prudent flag to false after true should be reflected by isPrudent()")
    void setPrudentFalseAfterTrue() {
        // given
        appender.setPrudent(true);
        assertTrue(appender.isPrudent(), "Pre‑condition: prudent should be true after first set");
        // when
        appender.setPrudent(false);
        boolean prudent = appender.isPrudent();
        // then
        assertFalse(prudent, "After calling setPrudent(false), isPrudent() must return false");
    }

    @Test
    @DisplayName("Toggle prudent flag multiple times – final value true")
    void togglePrudentMultipleTimes() {
        // given
        appender.setPrudent(true);
        appender.setPrudent(false);
        // when
        appender.setPrudent(true);
        // then
        assertTrue(appender.isPrudent(), "After true → false → true toggling, isPrudent() must return true");
    }

    @Test
    @DisplayName("Prudent flag remains true after start()")
    void prudentTrueAfterStart() {
        // given
        appender.setPrudent(true);
        // when
        appender.start();
        // then
        assertTrue(appender.isPrudent(), "Calling start() must not change a true prudent flag");
    }

    @Test
    @DisplayName("Prudent flag remains false after start()")
    void prudentFalseAfterStart() {
        // given
        appender.setPrudent(false);
        // when
        appender.start();
        // then
        assertFalse(appender.isPrudent(), "Calling start() must not change a false prudent flag");
    }

    @Test
    @DisplayName("setFile() does not modify default prudent flag (false)")
    void setFileDoesNotChangePrudent_DefaultFalse() {
        // given
        appender.setFile("/tmp/log.txt");
        // when / then
        assertFalse(appender.isPrudent(), "Calling setFile() should not affect the default prudent flag");
    }

    @Test
    @DisplayName("setFile() does not modify prudent flag when it is true")
    void setFileDoesNotChangePrudent_True() {
        // given
        appender.setPrudent(true);
        appender.setFile("/tmp/log.txt");
        // when / then
        assertTrue(appender.isPrudent(), "Calling setFile() must not reset a true prudent flag");
    }

    @Test
    @DisplayName("setAppend() does not modify default prudent flag (false)")
    void setAppendDoesNotChangePrudent_DefaultFalse() {
        // given
        appender.setAppend(false);
        // when / then
        assertFalse(appender.isPrudent(), "Calling setAppend() should not affect the default prudent flag");
    }

    @Test
    @DisplayName("setAppend() does not modify prudent flag when it is true")
    void setAppendDoesNotChangePrudent_True() {
        // given
        appender.setPrudent(true);
        appender.setAppend(false);
        // when / then
        assertTrue(appender.isPrudent(), "Calling setAppend() must not reset a true prudent flag");
    }

    @Test
    @DisplayName("Prudent flag stays true across multiple start/stop cycles")
    void prudentStabilityAcrossLifecycle() {
        // given
        appender.setPrudent(true);
        // when
        appender.start();
        appender.stop();
        appender.start();
        appender.stop();
        // then
        assertTrue(appender.isPrudent(), "Prudent flag must remain true after repeated start/stop cycles");
    }

    @Test
    @DisplayName("setBufferSize() does not modify default prudent flag (false)")
    void setBufferSizeDoesNotChangePrudent_DefaultFalse() {
        // given
        appender.setBufferSize(new FileSize(1024));
        // when / then
        assertFalse(appender.isPrudent(), "Calling setBufferSize() should not affect the default prudent flag");
    }

    @Test
    @DisplayName("setBufferSize() does not modify prudent flag when it is true")
    void setBufferSizeDoesNotChangePrudent_True() {
        // given
        appender.setPrudent(true);
        appender.setBufferSize(new FileSize(4096));
        // when / then
        assertTrue(appender.isPrudent(), "Calling setBufferSize() must not reset a true prudent flag");
    }
}
