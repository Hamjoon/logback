package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TriggeringPolicyBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link TriggeringPolicyBase#start()} method.
 */
public class TriggeringPolicyBase_start_1_SBTest {

    /**
     * A minimal concrete implementation of {@link TriggeringPolicyBase}
     * required for instantiation.
     */
    private static class DummyPolicy extends TriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(Object event) {
            // No real triggering logic needed for this test.
            return false;
        }
    }

    @Test
    public void testStart() {
        // Arrange: create a fresh instance of the concrete policy.
        DummyPolicy policy = new DummyPolicy();

        // Pre‑condition: the policy should not be started yet.
        assertFalse("Policy should be not started before start() is called", policy.isStarted());

        // Act: invoke the start method.
        policy.start();

        // Assert: the internal started flag must now be true.
        assertTrue("Policy should be started after start() is called", policy.isStarted());
    }
}
