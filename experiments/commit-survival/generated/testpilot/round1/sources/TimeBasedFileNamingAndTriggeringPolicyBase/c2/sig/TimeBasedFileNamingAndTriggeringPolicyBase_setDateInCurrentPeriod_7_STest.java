package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#setDateInCurrentPeriod(long)}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setDateInCurrentPeriod_7_STest {

    /**
     * Minimal concrete subclass that exposes the protected state needed for the test.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        // expose the protected field for verification
        long getDateInCurrentPeriod() {
            return this.dateInCurrentPeriod;
        }

        // required abstract methods – they are not used in this test
        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompaction() {
            return null;
        }

        @Override
        public void start() {
            // initialise the DateTokenConverter and RollingCalendar as the real implementation does
            if (this.fileNamePattern != null) {
                this.dtc = new DateTokenConverter(this.fileNamePattern);
            }
            super.start();
        }
    }

    @Test
    public void testSetDateInCurrentPeriod() {
        // Force a deterministic timezone for the test
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone originalTz = TimeZone.getDefault();
        TimeZone.setDefault(utc);
        try {
            // Build a concrete policy instance
            TestPolicy policy = new TestPolicy();

            // Mock Context (only needed to satisfy the base class)
            Context mockContext = Mockito.mock(Context.class);
            policy.setContext(mockContext);

            // Use a daily pattern – the granularity we want to test
            policy.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
            policy.start(); // initialise internal helpers

            // Choose an arbitrary timestamp: 2023‑03‑15 13:45:30 UTC
            Calendar cal = Calendar.getInstance(utc);
            cal.set(2023, Calendar.MARCH, 15, 13, 45, 30);
            cal.set(Calendar.MILLISECOND, 0);
            long timestamp = cal.getTimeInMillis();

            // Expected start of the period (midnight of the same day)
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long expectedPeriodStart = cal.getTimeInMillis();

            // Invoke the protected method via the subclass
            policy.setDateInCurrentPeriod(timestamp);

            // Verify that the internal dateInCurrentPeriod matches the expected start of day
            assertEquals("dateInCurrentPeriod should be set to the start of the day",
                    expectedPeriodStart, policy.getDateInCurrentPeriod());
        } finally {
            // Restore original timezone to avoid side‑effects on other tests
            TimeZone.setDefault(originalTz);
        }
    }
}
