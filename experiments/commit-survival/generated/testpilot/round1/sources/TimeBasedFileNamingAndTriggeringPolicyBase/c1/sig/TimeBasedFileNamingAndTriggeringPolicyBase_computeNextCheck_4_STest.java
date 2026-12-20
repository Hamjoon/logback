package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#computeNextCheck(long)}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_computeNextCheck_4_STest {

    /**
     * A minimal concrete subclass that exposes the protected {@code computeNextCheck}
     * method for testing.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        // No‑op implementations of the abstract methods.
        @Override
        public void start() {}
        @Override
        public void stop() {}
        @Override
        public boolean isStarted() { return true; }
        @Override
        public void rollover() {}
        @Override
        public String getCurrentFileName() { return null; }
        @Override
        public void setContext(ContextAwareBase context) {}

        /** Exposes the protected method as public for the test. */
        public long computeNextCheckPublic(long timestamp) {
            return super.computeNextCheck(timestamp);
        }
    }

    @Test
    public void testComputeNextCheck() {
        // Create the policy and configure a daily date pattern.
        TestPolicy policy = new TestPolicy();
        // The pattern used by Logback is of the form "%d{pattern}". The surrounding
        // characters are irrelevant for the date extraction logic.
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");

        // Use a fixed UTC calendar to avoid locale / timezone side‑effects.
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.set(Calendar.YEAR, 2023);
        utcCal.set(Calendar.MONTH, Calendar.JANUARY); // 0‑based
        utcCal.set(Calendar.DAY_OF_MONTH, 1);
        utcCal.set(Calendar.HOUR_OF_DAY, 10);
        utcCal.set(Calendar.MINUTE, 15);
        utcCal.set(Calendar.SECOND, 30);
        utcCal.set(Calendar.MILLISECOND, 0);
        long now = utcCal.getTimeInMillis();

        // Expected next check: start of the next day (2023‑01‑02 00:00:00 UTC).
        utcCal.set(Calendar.YEAR, 2023);
        utcCal.set(Calendar.MONTH, Calendar.JANUARY);
        utcCal.set(Calendar.DAY_OF_MONTH, 2);
        utcCal.set(Calendar.HOUR_OF_DAY, 0);
        utcCal.set(Calendar.MINUTE, 0);
        utcCal.set(Calendar.SECOND, 0);
        utcCal.set(Calendar.MILLISECOND, 0);
        long expectedNext = utcCal.getTimeInMillis();

        long actualNext = policy.computeNextCheckPublic(now);

        // Verify that the computed next check matches the expected start‑of‑next‑day.
        assertEquals("computeNextCheck should return the start of the next day", expectedNext, actualNext);
        // Also ensure it is strictly greater than the current timestamp.
        assertTrue("Next check must be after the current timestamp", actualNext > now);
    }
}
