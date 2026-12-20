package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ContextBase_isStarted_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh ContextBase instance
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no side‑effects leak between tests
        context = null;
    }

    @Test
    void isStartedShouldBeFalseByDefault() {
        // GIVEN a newly created ContextBase (handled in @BeforeEach)
        // WHEN we query its started state
        // THEN it should be false
        assertFalse(context.isStarted(), "ContextBase should not be started after construction");
    }

    @Test
    void isStartedShouldBeTrueAfterStart() {
        // GIVEN a ContextBase that has not been started yet
        assertFalse(context.isStarted(), "Pre‑condition: not started");
        // WHEN we start it
        context.start();
        // THEN isStarted() must return true
        assertTrue(context.isStarted(), "ContextBase should be started after calling start()");
    }

    @Test
    void isStartedShouldReturnFalseAfterStop() {
        // GIVEN a ContextBase that has been started
        context.start();
        assertTrue(context.isStarted(), "Pre‑condition: should be started");
        // WHEN we stop it
        context.stop();
        // THEN isStarted() must return false again
        assertFalse(context.isStarted(), "ContextBase should not be started after calling stop()");
    }

    @Test
    void startIsIdempotent() {
        // GIVEN a ContextBase that is started once
        context.start();
        assertTrue(context.isStarted(), "Pre‑condition: should be started");
        // WHEN we call start() again
        context.start();
        // THEN the started flag remains true (no exception, no state change)
        assertTrue(context.isStarted(), "Calling start() repeatedly must keep the context started");
    }

    @Test
    void stopIsIdempotent() {
        // GIVEN a ContextBase that is not started
        assertFalse(context.isStarted(), "Pre‑condition: not started");
        // WHEN we call stop() (should be safe even if not started)
        context.stop();
        // THEN the started flag stays false
        assertFalse(context.isStarted(), "Calling stop() on a non‑started context must keep it not started");
    }

    @Test
    void stopIsIdempotentWhenNeverStarted() {
        // GIVEN a ContextBase that is not started
        assertFalse(context.isStarted(), "Pre‑condition: not started");
        // WHEN we call stop() (should be safe even if not started)
        context.stop();
        // THEN the started flag stays false
        assertFalse(context.isStarted(), "Calling stop() on a non‑started context must keep it not started");
    }

    @Test
    void stopIsIdempotentAfterStart() {
        // GIVEN a ContextBase that has been started and then stopped
        context.start();
        context.stop();
        assertFalse(context.isStarted(), "Pre‑condition: should be stopped");
        // WHEN we call stop() again
        context.stop();
        // THEN the started flag remains false
        assertFalse(context.isStarted(), "Calling stop() repeatedly must keep the context stopped");
    }
}
