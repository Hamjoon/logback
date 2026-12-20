package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentTime_9_STest {

    @Test
    public void testGetCurrentTime() {
        // Create a minimal concrete instance of the abstract base class.
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy = new TimeBasedFileNamingAndTriggeringPolicyBase<Object>() {
            @Override
            public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
                return null;
            }

            @Override
            public String getCurrentPeriodsFileName() {
                return null;
            }

            @Override
            public void setFileNamePattern(String pattern) {
                // no‑op for this test
            }

            @Override
            public void start() {
                // no‑op for this test
            }

            @Override
            public void stop() {
                // no‑op for this test
            }

            @Override
            public boolean isStarted() {
                return true;
            }
        };

        // Capture timestamps before and after the call.
        long before = System.currentTimeMillis();
        long current = policy.getCurrentTime();
        long after = System.currentTimeMillis();

        // The returned value should be within the window defined by before/after.
        assertTrue("getCurrentTime() should return a time between the surrounding system calls",
                current >= before && current <= after);
    }
}
