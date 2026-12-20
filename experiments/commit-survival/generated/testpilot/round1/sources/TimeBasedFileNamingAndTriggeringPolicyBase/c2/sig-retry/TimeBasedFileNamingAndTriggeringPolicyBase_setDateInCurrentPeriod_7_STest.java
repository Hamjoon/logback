package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#setDateInCurrentPeriod(long)}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setDateInCurrentPeriod_7_STest {

    /**
     * Minimal concrete subclass that exposes the protected state needed for the test
     * and implements the abstract methods of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        /** expose the protected {@code dateInCurrentPeriod} for verification */
        Instant getDateInCurrentPeriod() {
            return this.dateInCurrentPeriod;
        }

        /** required abstract method – not used in this test */
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }

        /** required abstract method – not used in this test */
        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return null;
        }

        /** required abstract method – not used in this test */
        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompaction() {
            return null;
        }
    }

    @Test
    public void testSetDateInCurrentPeriod() throws Exception {
        // Force a deterministic timezone for the test
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone originalTz = TimeZone.getDefault();
        TimeZone.setDefault(utc);
        try {
            // -----------------------------------------------------------------
            // Build a concrete policy instance and initialise the required fields
            // -----------------------------------------------------------------
            TestPolicy policy = new TestPolicy();

            // Mock Context (only needed to satisfy the base class)
            Context mockContext = Mockito.mock(Context.class);
            policy.setContext(mockContext);

            // The base class stores the pattern in a private field called
            // "fileNamePattern".  We set it via reflection because the public
            // setter is not available in the version used for the kata.
            Field patternField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getDeclaredField("fileNamePattern");
            patternField.setAccessible(true);
            patternField.set(policy, "log-%d{yyyy-MM-dd}.txt");

            // Initialise internal helpers (DateTokenConverter, RollingCalendar, …)
            policy.start();

            // ---------------------------------------------------------------
            // Build a timestamp that falls inside a day (UTC) and compute the
            // expected start‑of‑day instant for that day.
            // ---------------------------------------------------------------
            Calendar cal = Calendar.getInstance(utc);
            cal.set(2023, Calendar.MARCH, 15, 13, 45, 30);
            cal.set(Calendar.MILLISECOND, 0);
            long timestamp = cal.getTimeInMillis();

            // start of the same day (midnight UTC)
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Instant expectedPeriodStart = Instant.ofEpochMilli(cal.getTimeInMillis());

            // ---------------------------------------------------------------
            // Invoke the protected method via the concrete subclass
            // ---------------------------------------------------------------
            policy.setDateInCurrentPeriod(timestamp);

            // ---------------------------------------------------------------
            // Verify that the internal state matches the expected start of day
            // ---------------------------------------------------------------
            assertEquals("dateInCurrentPeriod should be set to the start of the day",
                    expectedPeriodStart, policy.getDateInCurrentPeriod());
        } finally {
            // Restore original timezone to avoid side‑effects on other tests
            TimeZone.setDefault(originalTz);
        }
    }
}
