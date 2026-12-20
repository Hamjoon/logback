package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;

@ExtendWith(MockitoExtension.class)
class TriggeringPolicyBase_stop_Test {

    private DummyTriggeringPolicy policy;

    /**
     * Concrete implementation used only for testing the base class behaviour.
     */
    private static class DummyTriggeringPolicy extends TriggeringPolicyBase<Object> {

        // No need to override {@code start()} – the implementation in
        // {@link TriggeringPolicyBase} already handles the {@code started}
        // flag correctly.
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // Dummy implementation – not used in these tests.
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new DummyTriggeringPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        policy = null;
    }

    @Test
    void stopShouldSetStartedFlagToFalse() {
        // GIVEN – a freshly created policy (started flag is false by default)
        // WHEN
        policy.stop();
        // THEN
        assertFalse(policy.isStarted(), "After invoking stop(), the policy must report that it is not started.");
    }

    @Test
    @DisplayName("stop() on a never‑started policy leaves isStarted() false")
    void stopOnNeverStartedPolicy() {
        // GIVEN – a freshly created policy (started flag is false by default)
        // WHEN
        policy.stop();
        // THEN
        assertFalse(policy.isStarted(), "After invoking stop() on a never‑started policy, isStarted() must be false.");
    }

    @Test
    @DisplayName("stop() after the policy has been started resets the flag")
    void stopAfterStartedPolicy() {
        // GIVEN – policy is started
        policy.start();
        assertTrue(policy.isStarted(), "Precondition: policy should be started before stop()");
        // WHEN
        policy.stop();
        // THEN
        assertFalse(policy.isStarted(), "After invoking stop() on a started policy, isStarted() must be false.");
    }

    @Test
    @DisplayName("multiple consecutive stop() calls are idempotent")
    void multipleStopsAreIdempotent() {
        // GIVEN – policy is in its default (not started) state
        assertFalse(policy.isStarted());
        // WHEN – call stop() several times
        policy.stop();
        policy.stop();
        policy.stop();
        // THEN – flag remains false and no exception is thrown
        assertFalse(policy.isStarted(), "Repeated stop() invocations must leave isStarted() false without side effects.");
    }

    @Test
    @DisplayName("policy can be started again after a stop, and stop() works again")
    void startAfterStopThenStopAgain() {
        // 1️⃣ Start the policy
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started after first start()");
        // 2️⃣ Stop it
        policy.stop();
        assertFalse(policy.isStarted(), "Policy must be stopped after first stop()");
        // 3️⃣ Restart
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started again after second start()");
        // 4️⃣ Stop again
        policy.stop();
        assertFalse(policy.isStarted(), "Policy must be stopped after second stop()");
    }
}
