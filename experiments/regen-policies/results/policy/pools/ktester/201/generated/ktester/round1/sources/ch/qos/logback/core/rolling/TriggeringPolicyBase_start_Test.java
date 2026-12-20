package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.io.File;

@ExtendWith(MockitoExtension.class)
class TriggeringPolicyBase_start_Test {

    private TestTriggeringPolicy policy;

    /**
     * Simple concrete implementation of the abstract class under test.
     */
    private static class TestTriggeringPolicy extends TriggeringPolicyBase<Object> {

        /**
         * Returns the value of the private {@code start} flag using reflection.
         *
         * @return {@code true} if {@link #start()} has been called, otherwise {@code false}
         */
        @Override
        public boolean isStarted() {
            try {
                Field startField = TriggeringPolicyBase.class.getDeclaredField("start");
                startField.setAccessible(true);
                return (boolean) startField.get(this);
            } catch (ReflectiveOperationException e) {
                // In a test scenario we can wrap this in a RuntimeException.
                throw new IllegalStateException("Unable to access start flag", e);
            }
        }

        @Override
        public void stop() {
            // No‑op implementation for the abstract contract.
        }

        /**
         * Dummy implementation required by {@link TriggeringPolicyBase}.
         *
         * @param file  the file being examined (ignored in this test implementation)
         * @param event the event (ignored in this test implementation)
         * @return always {@code false}
         */
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // For the purpose of these tests the actual triggering logic is irrelevant.
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TestTriggeringPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        policy = null;
    }

    /**
     * Verifies that calling {@code start()} on a {@link TriggeringPolicyBase}
     * instance sets its internal {@code start} flag to {@code true}.
     *
     * @throws Exception if reflection fails (should not happen in this test)
     */
    @Test
    void start_shouldSetInternalStartedFlagToTrue() throws Exception {
        // GIVEN – a freshly constructed policy (handled in @BeforeEach)
        // WHEN
        policy.start();
        // THEN – the private field "start" must be true
        Field startField = TriggeringPolicyBase.class.getDeclaredField("start");
        startField.setAccessible(true);
        boolean startedFlag = (boolean) startField.get(policy);
        assertTrue(startedFlag, "The internal 'start' flag should be true after invoking start()");
    }

    /**
     * Verify the default state of a newly created policy is *not* started.
     */
    @Test
    void defaultState_isStartedReturnsFalse() {
        // GIVEN – a fresh instance (handled by @BeforeEach)
        // THEN
        assertFalse(policy.isStarted(), "A newly constructed TriggeringPolicyBase should report not started");
    }

    /**
     * Verify that invoking {@code start()} sets the internal flag to {@code true}.
     */
    @Test
    void start_shouldSetStartedFlagToTrue() {
        // WHEN
        policy.start();
        // THEN
        assertTrue(policy.isStarted(), "isStarted() should return true after start() is called");
    }

    /**
     * Verify that calling {@code start()} multiple times is idempotent – the flag remains {@code true}.
     */
    @Test
    void start_calledTwice_shouldRemainStarted() {
        // WHEN
        policy.start();
        // second call – should have no adverse effect
        policy.start();
        // THEN
        assertTrue(policy.isStarted(), "isStarted() should stay true after start() is called more than once");
    }

    /**
     * Ensure that {@code start()} executes without throwing any exception.
     */
    @Test
    void start_shouldNotThrowException() {
        assertDoesNotThrow(() -> policy.start(), "Calling start() should not throw any exception");
    }

    /**
     * Additional low‑level verification that the private field {@code start} is indeed
     * set to {@code true} after invoking {@code start()}. This uses reflection directly,
     * complementing the public {@code isStarted()} contract test above.
     *
     * @throws Exception if reflection fails (should not happen)
     */
    @Test
    void start_reflectionCheck_internalFlagTrue() throws Exception {
        // WHEN
        policy.start();
        // THEN – inspect the private field directly
        Field startField = TriggeringPolicyBase.class.getDeclaredField("start");
        startField.setAccessible(true);
        boolean flagValue = (boolean) startField.get(policy);
        assertTrue(flagValue, "Internal 'start' flag must be true after start()");
    }
}
