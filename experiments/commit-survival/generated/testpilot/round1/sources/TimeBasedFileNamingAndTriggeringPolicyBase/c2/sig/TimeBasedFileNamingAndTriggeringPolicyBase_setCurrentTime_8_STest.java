package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#setCurrentTime(long)}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setCurrentTime_8_STest {

    /**
     * Minimal concrete implementation of the abstract base class so that we can
     * invoke the protected {@code setCurrentTime} method and inspect the
     * {@code currentTime} and {@code nextCheck} fields.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase {

        @Override
        public String getCurrentPeriodsFileName() {
            return "dummy";
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return "dummy";
        }

        /** Expose the protected {@code currentTime} field for assertions. */
        long getCurrentTimeField() {
            return currentTime;
        }

        /** Expose the protected {@code nextCheck} field for assertions. */
        long getNextCheckField() {
            return nextCheck;
        }
    }

    @Test
    public void testSetCurrentTime() {
        // Force UTC to make the test deterministic regardless of the host TZ.
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone originalTz = TimeZone.getDefault();
        TimeZone.setDefault(utc);
        try {
            // 2021‑03‑15 10:30:45.123 UTC
            long inputMillis = 1615807845123L;

            TestPolicy policy = new TestPolicy();
            // Use a daily pattern – the next check should be the start of the next day.
            policy.setDatePattern("yyyy-MM-dd");

            // Invoke the method under test.
            policy.setCurrentTime(inputMillis);

            // Verify that the internal currentTime field was updated.
            assertEquals("currentTime should be set to the supplied value",
                    inputMillis, policy.getCurrentTimeField());

            // Compute the expected nextCheck (midnight of the following day).
            Calendar cal = Calendar.getInstance(utc);
            cal.setTimeInMillis(inputMillis);
            cal.add(Calendar.DATE, 1);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long expectedNextCheck = cal.getTimeInMillis();

            assertEquals("nextCheck should be the start of the next day",
                    expectedNextCheck, policy.getNextCheckField());
        } finally {
            // Restore the original default time zone to avoid side‑effects on other tests.
            TimeZone.setDefault(originalTz);
        }
    }
}
