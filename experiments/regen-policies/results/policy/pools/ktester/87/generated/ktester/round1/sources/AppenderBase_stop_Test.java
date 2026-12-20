package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppenderBase_stop_Test {

    private TestAppender appender;

    /**
     * Simple concrete appender used only for testing the base behaviour.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – we are not testing actual appending logic here.
        }

        /**
         * Helper to set the {@code started} flag directly.
         */
        void setStarted(boolean started) {
            this.started = started;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    @DisplayName("stop() sets started flag to false")
    void stopShouldResetStartedFlag() {
        // given: the appender is marked as started
        appender.setStarted(true);
        assertTrue(appender.isStarted(), "Precondition: appender must be started");
        // when: stop() is invoked
        appender.stop();
        // then: the started flag is cleared
        assertFalse(appender.isStarted(), "stop() should set started to false");
    }

    @Test
    @DisplayName("stop() is idempotent when already stopped")
    void stopIsIdempotentWhenAlreadyStopped() {
        // given: the appender is not started
        assertFalse(appender.isStarted(), "Precondition: appender must be stopped");
        // when: stop() is called repeatedly
        appender.stop();
        // second call should have no adverse effect
        appender.stop();
        // then: the started flag remains false
        assertFalse(appender.isStarted(), "stop() should leave started as false");
    }

    @Test
    @DisplayName("stop() after start() clears the flag")
    void stopAfterStartClearsFlag() {
        // given: start the appender using the public start() method
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started after start()");
        // when: stop() is invoked
        appender.stop();
        // then: the started flag is cleared
        assertFalse(appender.isStarted(), "stop() should clear the started flag");
    }

    @Test
    @DisplayName("stop() does not alter the appender name")
    void stopDoesNotChangeName() {
        // given: set a name on the appender
        String expectedName = "TestAppenderName";
        appender.setName(expectedName);
        assertEquals(expectedName, appender.getName(), "Precondition: name must be set correctly");
        // when: stop() is called (whether started or not does not matter)
        appender.stop();
        // then: the name remains unchanged
        assertEquals(expectedName, appender.getName(), "stop() should not modify the appender's name");
    }
}
