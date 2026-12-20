package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#computeNextCheck(long)}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_computeNextCheck_4_STest {

    /**
     * Minimal concrete subclass that:
     * <ul>
     *   <li>exposes the protected {@code computeNextCheck} method for testing,</li>
     *   <li>exposes the protected {@code setFileNamePattern} method,</li>
     *   <li>provides dummy implementations for the abstract methods required by the base class.</li>
     * </ul>
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        /* --------------------------------------------------------------------- */
        /*  Implement the abstract methods required by TriggeringPolicy & base  */
        /* --------------------------------------------------------------------- */

        @Override
        public void start() {
            // Let the superclass perform its initialisation (creates RollingCalendar, etc.)
            super.start();
        }

        @Override
        public void stop() {
            // No resources to release for this test implementation.
        }

        @Override
        public boolean isStarted() {
            // The policy is considered started after {@link #start()} has been called.
            return true;
        }

        @Override
        public void rollover() {
            // No rollover logic needed for this test.
        }

        @Override
        public String getCurrentFileName() {
            // Not used in this test.
            return null;
        }

        // TriggeringPolicy has two overloads – implement both with dummy logic.
        @Override
        public boolean isTriggeringEvent(File file) {
            return false;
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }

        /* --------------------------------------------------------------------- */
        /*  Helper methods to expose protected functionality to the test code   */
        /* --------------------------------------------------------------------- */

        /** Exposes {@code setFileNamePattern(String)} (protected in the base class). */
        public void setFileNamePatternPublic(String pattern) {
            super.setFileNamePattern(pattern);
        }

        /** Exposes {@code computeNextCheck(long)} (protected in the base class). */
        public long computeNextCheckPublic(long timestamp) {
            return super.computeNextCheck(timestamp);
        }
    }

    @Test
    public void testComputeNextCheck() {
        // -----------------------------------------------------------------
        // 1. Build the policy and configure a daily date pattern.
        // -----------------------------------------------------------------
        TestPolicy policy = new TestPolicy();
        // The pattern used by Logback is of the form "%d{pattern}".
        policy.setFileNamePatternPublic("log-%d{yyyy-MM-dd}.txt");
        // Initialise internal structures (RollingCalendar, etc.).
        policy.start();

        // -----------------------------------------------------------------
        // 2. Fixed UTC calendar – avoids locale / timezone side‑effects.
        // -----------------------------------------------------------------
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.set(Calendar.YEAR, 2023);
        utcCal.set(Calendar.MONTH, Calendar.JANUARY); // 0‑based
        utcCal.set(Calendar.DAY_OF_MONTH, 1);
        utcCal.set(Calendar.HOUR_OF_DAY, 10);
        utcCal.set(Calendar.MINUTE, 15);
        utcCal.set(Calendar.SECOND, 30);
        utcCal.set(Calendar.MILLISECOND, 0);
        long now = utcCal.getTimeInMillis();

        // -----------------------------------------------------------------
        // 3. Expected next check: start of the next day (2023‑01‑02 00:00:00 UTC).
        // -----------------------------------------------------------------
        utcCal.set(Calendar.YEAR, 2023);
        utcCal.set(Calendar.MONTH, Calendar.JANUARY);
        utcCal.set(Calendar.DAY_OF_MONTH, 2);
        utcCal.set(Calendar.HOUR_OF_DAY, 0);
        utcCal.set(Calendar.MINUTE, 0);
        utcCal.set(Calendar.SECOND, 0);
        utcCal.set(Calendar.MILLISECOND, 0);
        long expectedNext = utcCal.getTimeInMillis();

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        long actualNext = policy.computeNextCheckPublic(now);

        // -----------------------------------------------------------------
        // 5. Verify the result.
        // -----------------------------------------------------------------
        assertEquals("computeNextCheck should return the start of the next day",
                expectedNext, actualNext);
        assertTrue("Next check must be after the current timestamp",
                actualNext > now);
    }
}
