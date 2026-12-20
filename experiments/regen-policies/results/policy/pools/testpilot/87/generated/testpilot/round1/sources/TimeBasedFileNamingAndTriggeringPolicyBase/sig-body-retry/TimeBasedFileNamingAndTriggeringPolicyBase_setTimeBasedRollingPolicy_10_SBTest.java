package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import ch.qos.logback.classic.spi.ILoggingEvent;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#setTimeBasedRollingPolicy(TimeBasedRollingPolicy)}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setTimeBasedRollingPolicy_10_SBTest {

    /**
     * A minimal concrete implementation of {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * required to instantiate the abstract class.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<ILoggingEvent> {

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public boolean isTriggeringEvent(java.io.File activeFile, ILoggingEvent event) {
            return false;
        }

        @Override
        public void rollover() {
            // no‑op
        }

        /** Expose the protected getter for testing purposes. */
        public TimeBasedRollingPolicy<ILoggingEvent> getTimeBasedRollingPolicyPublic() {
            return super.getTimeBasedRollingPolicy();
        }
    }

    @Test
    public void testSetTimeBasedRollingPolicy() {
        // Arrange: create the policy under test and a mock TimeBasedRollingPolicy
        DummyPolicy policy = new DummyPolicy();
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<ILoggingEvent> mockTbrp = Mockito.mock(TimeBasedRollingPolicy.class);

        // Act: set the mock rolling policy
        policy.setTimeBasedRollingPolicy(mockTbrp);

        // Assert: the internal field should now reference the mock instance
        assertSame("The TimeBasedRollingPolicy should be stored unchanged",
                mockTbrp, policy.getTimeBasedRollingPolicyPublic());

        // Act again with a null value to verify that null is accepted
        policy.setTimeBasedRollingPolicy(null);

        // Assert that the getter now returns null
        assertNull("Setting a null TimeBasedRollingPolicy should clear the reference",
                policy.getTimeBasedRollingPolicyPublic());
    }
}
