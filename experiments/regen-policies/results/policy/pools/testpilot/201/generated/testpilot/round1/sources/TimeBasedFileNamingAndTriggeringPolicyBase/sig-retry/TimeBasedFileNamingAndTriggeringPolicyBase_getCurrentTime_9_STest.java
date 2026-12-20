package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getCurrentTime()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentTime_9_STest {

    /**
     * Minimal concrete implementation of {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * that satisfies the abstract contract without adding any extra behaviour.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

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
            return true;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public long getCurrentTimeInPeriod() {
            return 0L;
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return null;
        }

        @Override
        public String getElapsedPeriodsFileName(long elapsedPeriods) {
            return null;
        }
    }

    @Test
    public void testGetCurrentTime() {
        // Use a real instance of the concrete subclass – no mocking needed.
        DummyPolicy policy = new DummyPolicy();

        long before = System.currentTimeMillis();
        long current = policy.getCurrentTime();   // method under test
        long after = System.currentTimeMillis();

        // The value returned by getCurrentTime() should be within the bounds of the two system reads
        assertTrue("Current time should be >= time before call", current >= before);
        assertTrue("Current time should be <= time after call", current <= after);
    }
}
