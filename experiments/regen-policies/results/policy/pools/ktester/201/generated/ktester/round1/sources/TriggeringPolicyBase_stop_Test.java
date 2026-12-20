package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;

@ExtendWith(MockitoExtension.class)
class TriggeringPolicyBase_stop_Test {

    private TestTriggeringPolicy policy;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestTriggeringPolicy extends TriggeringPolicyBase<Object> {

        @Override
        public void start() {
            // The base class does not implement start(), so we set the flag ourselves.
            // This mirrors the expected behaviour of a real implementation.
            try {
                java.lang.reflect.Field f = TriggeringPolicyBase.class.getDeclaredField("start");
                f.setAccessible(true);
                f.set(this, true);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public boolean isStarted() {
            try {
                java.lang.reflect.Field f = TriggeringPolicyBase.class.getDeclaredField("start");
                f.setAccessible(true);
                return (boolean) f.get(this);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * The abstract method from {@link TriggeringPolicyBase} that must be
         * implemented. For the purposes of these tests the concrete behaviour is
         * irrelevant, so we simply return {@code false}.
         */
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }
    }

    /**
     * Subclass that adds its own state – used for the “state preservation” test.
     */
    private static class StatefulPolicy extends TestTriggeringPolicy {

        private String extraState = "initial";

        void setExtraState(String value) {
            this.extraState = value;
        }

        String getExtraState() {
            return this.extraState;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TestTriggeringPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        policy = null;
    }

    @Test
    void stopShouldSetStartedFlagToFalse() {
        // Given: the policy has been started
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started after start()");
        // When: stop is invoked
        policy.stop();
        // Then: the started flag must be false
        assertFalse(policy.isStarted(), "Policy should not be started after stop()");
    }

    @Test
    void stopShouldSetStartedFlagToFalse_whenPolicyWasStarted() {
        // Given: the policy has been started
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started after start()");
        // When: stop is invoked
        policy.stop();
        // Then: the started flag must be false
        assertFalse(policy.isStarted(), "Policy should not be started after stop()");
    }

    @Test
    void stopShouldLeaveFlagFalse_whenPolicyWasAlreadyStopped() {
        // Given: a freshly created policy (start flag = false)
        assertFalse(policy.isStarted(), "Policy should initially be not started");
        // When: stop is invoked
        policy.stop();
        // Then: flag remains false and no exception is thrown
        assertFalse(policy.isStarted(), "Policy should still be not started after stop()");
    }

    @Test
    void stopOnFreshInstanceShouldNotThrowException_andRemainNotStarted() {
        // When: stop is called on a never‑started instance
        assertDoesNotThrow(() -> policy.stop(), "stop() should not throw");
        // Then: the policy stays not started
        assertFalse(policy.isStarted(), "Policy should remain not started");
    }

    @Test
    void stopTwiceOnFreshInstanceIsIdempotent() {
        // First call – should not throw
        assertDoesNotThrow(() -> policy.stop(), "First stop() should not throw");
        assertFalse(policy.isStarted(), "Policy should still be not started after first stop()");
        // Second call – also should not throw and flag stays false
        assertDoesNotThrow(() -> policy.stop(), "Second stop() should not throw");
        assertFalse(policy.isStarted(), "Policy should still be not started after second stop()");
    }

    @Test
    void stopTwiceAfterStartIsIdempotent() {
        // Arrange: start the policy
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started before stopping");
        // First stop – normal behaviour
        assertDoesNotThrow(() -> policy.stop(), "First stop() should not throw");
        assertFalse(policy.isStarted(), "Policy should be not started after first stop()");
        // Second stop – must be safe and keep flag false
        assertDoesNotThrow(() -> policy.stop(), "Second stop() should not throw");
        assertFalse(policy.isStarted(), "Policy should remain not started after second stop()");
    }

    @Test
    void startAfterStopShouldSetFlagToTrueAgain() {
        // Start → stop → start sequence
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started after first start()");
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should be not started after stop()");
        // reuse same start() implementation
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started again after second start()");
    }

    @Test
    void stopShouldNotAffectSubclassSpecificState() {
        // Use the subclass that holds extra mutable state
        StatefulPolicy stateful = new StatefulPolicy();
        stateful.setExtraState("changed");
        assertEquals("changed", stateful.getExtraState(), "Pre‑condition: extra state must be set to 'changed'");
        // Ensure the policy is started so that stop() will actually modify the base flag
        stateful.start();
        assertTrue(stateful.isStarted(), "Stateful policy should be started before stop()");
        // Invoke stop – should only toggle the base 'start' flag
        assertDoesNotThrow(() -> stateful.stop(), "stop() on subclass should not throw");
        assertFalse(stateful.isStarted(), "Base start flag must be false after stop()");
        // Verify subclass field is untouched
        assertEquals("changed", stateful.getExtraState(), "Subclass-specific field must remain unchanged after stop()");
    }
}
