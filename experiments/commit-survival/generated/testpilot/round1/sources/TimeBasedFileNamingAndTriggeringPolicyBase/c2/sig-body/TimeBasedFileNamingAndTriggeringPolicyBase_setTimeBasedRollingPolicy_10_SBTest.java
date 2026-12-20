package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#setTimeBasedRollingPolicy(TimeBasedRollingPolicy)}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setTimeBasedRollingPolicy_10_SBTest {

    /**
     * Minimal concrete subclass that exposes the protected {@code tbrp} field via a getter.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(Object event) {
            return false;
        }

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        TimeBasedRollingPolicy<Object> getTbrp() {
            return this.tbrp;
        }
    }

    @Test
    public void testSetTimeBasedRollingPolicy() {
        // Arrange: create the policy under test and a mock rolling policy
        TestPolicy policy = new TestPolicy();
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = Mockito.mock(TimeBasedRollingPolicy.class);

        // Act: set the rolling policy
        policy.setTimeBasedRollingPolicy(mockTbrp);

        // Assert: the internal field should reference the mock we passed
        assertSame("The TimeBasedRollingPolicy should be stored in the protected field",
                mockTbrp, policy.getTbrp());
    }
}
