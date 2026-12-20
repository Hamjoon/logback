package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import java.io.File;
import org.junit.Test;
import static org.junit.Assert.*;

public class TriggeringPolicyBase_stop_2_STest {

    /**
     * A minimal concrete implementation of {@link TriggeringPolicyBase} so that we can
     * instantiate it and exercise the {@code stop()} method inherited from {@link ContextAwareBase}.
     *
     * The {@link TriggeringPolicy} interface in this version of Logback defines the
     * {@code isTriggeringEvent(File, E)} method, so we provide a simple implementation that
     * always returns {@code false}.
     */
    private static class DummyPolicy extends TriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // No real triggering logic needed for this test.
            return false;
        }
    }

    @Test
    public void testStop() {
        // Arrange: create a fresh policy instance.
        DummyPolicy policy = new DummyPolicy();

        // Pre‑condition: the policy should not be started yet.
        assertFalse("Policy should be initially stopped", policy.isStarted());

        // Act: start the policy and verify it is started.
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Act: stop the policy.
        policy.stop();

        // Assert: after stop() the policy must report not started.
        assertFalse("Policy should be stopped after stop()", policy.isStarted());
    }
}
