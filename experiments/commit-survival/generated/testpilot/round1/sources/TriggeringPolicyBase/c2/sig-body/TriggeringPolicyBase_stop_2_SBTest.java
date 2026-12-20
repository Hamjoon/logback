package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests the {@code stop()} method of {@link TriggeringPolicyBase}.
 * The method should set the internal {@code started} flag to {@code false}.
 */
public class TriggeringPolicyBase_stop_2_SBTest {

    @Test
    public void testStop() {
        // Create a concrete instance of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(File file, Object event) {
                // Simple stub implementation – not relevant for this test
                return false;
            }
        };

        // Initially the policy must not be started
        assertFalse("Policy should be stopped initially", policy.isStarted());

        // Start the policy – this should set the internal flag to true
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Invoke stop() – the flag must become false
        policy.stop();
        assertFalse("Policy should be stopped after stop()", policy.isStarted());

        // Re‑invoking stop() must leave the flag false (idempotent behaviour)
        policy.stop();
        assertFalse("Policy should remain stopped after a second stop()", policy.isStarted());
    }
}
