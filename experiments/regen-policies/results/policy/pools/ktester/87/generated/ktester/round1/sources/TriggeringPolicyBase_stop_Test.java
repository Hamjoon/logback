package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.File;

@ExtendWith(MockitoExtension.class)
class TriggeringPolicyBase_stop_Test {

    /**
     * Minimal concrete implementation of {@link TriggeringPolicyBase}.
     * The generic type parameter is {@code Object} because the tests do not
     * depend on any specific event type.
     *
     * <p>The only abstract method of {@link TriggeringPolicyBase} is
     * {@link #isTriggeringEvent(File, Object)}; for the purpose of these tests we
     * simply return {@code false}.</p>
     */
    private static class DummyTriggeringPolicy extends TriggeringPolicyBase<Object> {

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // The triggering logic is irrelevant for the lifecycle tests.
            return false;
        }
    }

    @Test
    void stopShouldMarkPolicyAsNotStarted() {
        // GIVEN: a concrete instance of TriggeringPolicyBase
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        // WHEN: the policy is started
        policy.start();
        // THEN: it reports being started
        assertTrue(policy.isStarted(), "Policy should be started after start()");
        // WHEN: stop() is invoked
        policy.stop();
        // THEN: it reports not being started
        assertFalse(policy.isStarted(), "Policy should not be started after stop()");
    }

    /**
     * Parameterized test that checks the behaviour of {@code stop()} when the
     * policy is either already started or not started.
     *
     * @param initiallyStarted {@code true} to start the policy before stopping,
     *                         {@code false} to leave it untouched.
     */
    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void stopIsIdempotentRegardlessOfInitialState(boolean initiallyStarted) {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        // Optional start depending on the parameter
        if (initiallyStarted) {
            policy.start();
            assertTrue(policy.isStarted(), "Pre‑condition: policy must be started");
        } else {
            assertFalse(policy.isStarted(), "Pre‑condition: policy must not be started");
        }
        // First stop – should always result in not started
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should be not started after first stop()");
        // Second stop – should remain not started and not throw
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should stay not started after second stop()");
    }

    /**
     * Ensures that after a policy has been stopped it can be started again.
     */
    @Test
    void canStartAfterStop() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        // Start → stop
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started");
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should be stopped");
        // Start again
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started again after stop()");
    }
}
