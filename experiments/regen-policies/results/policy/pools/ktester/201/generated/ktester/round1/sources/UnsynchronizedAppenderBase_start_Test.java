package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_start_Test {

    private TestAppender appender;

    /**
     * A minimal concrete subclass used only for testing the base class behaviour.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – not needed for the start() tests.
        }
    }

    /**
     * Subclass that overrides {@code append} with observable side‑effects.
     */
    private static class AppendCountingAppender extends UnsynchronizedAppenderBase<String> {

        int appendCalls = 0;

        @Override
        protected void append(String eventObject) {
            // simple side‑effect to prove the method is invoked elsewhere
            appendCalls++;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test in case a future test adds
        // more complex behaviour.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    @DisplayName("start() should set the started flag to true")
    void startShouldMarkAppenderAsStarted() {
        // Given: a freshly created appender (started == false)
        assertFalse(appender.isStarted(), "Precondition: appender must not be started");
        // When: start() is invoked
        appender.start();
        // Then: the appender reports it is started
        assertTrue(appender.isStarted(), "Appender should be marked as started after start()");
    }

    @Test
    @DisplayName("start() is idempotent – repeated calls keep the started flag true")
    void startIsIdempotent() {
        // Given: the appender has already been started
        appender.start();
        assertTrue(appender.isStarted(), "Precondition: appender must be started");
        // When: start() is called again
        appender.start();
        // Then: the started flag remains true and no exception is thrown
        assertTrue(appender.isStarted(), "Appender should remain started after repeated start()");
    }

    @Test
    @DisplayName("start() after stop() re‑activates the appender")
    void startAfterStopReactivatesAppender() {
        // Given: the appender has been started and then stopped
        appender.start();
        assertTrue(appender.isStarted(), "Precondition: appender must be started before stop()");
        appender.stop();
        assertFalse(appender.isStarted(), "Precondition: appender must be stopped before re‑starting");
        // When: start() is invoked again
        appender.start();
        // Then: the appender reports it is started again
        assertTrue(appender.isStarted(), "Appender should be started after calling start() following a stop()");
    }

    @Test
    @DisplayName("subclass overriding append() does not affect start() behaviour")
    void subclassWithCustomAppendDoesNotAffectStart() {
        // Use a subclass that provides a concrete append implementation with a side‑effect.
        AppendCountingAppender customAppender = new AppendCountingAppender();
        // Pre‑condition checks
        assertFalse(customAppender.isStarted(), "Precondition: custom appender must not be started");
        assertEquals(0, customAppender.appendCalls, "Precondition: no append calls should have occurred yet");
        // When: start() is called
        customAppender.start();
        // Then: the started flag is true and the custom append implementation has not been invoked
        // (start() must not trigger append()).
        assertTrue(customAppender.isStarted(), "Custom appender should be marked as started");
        assertEquals(0, customAppender.appendCalls, "append() should not be called by start()");
    }
}