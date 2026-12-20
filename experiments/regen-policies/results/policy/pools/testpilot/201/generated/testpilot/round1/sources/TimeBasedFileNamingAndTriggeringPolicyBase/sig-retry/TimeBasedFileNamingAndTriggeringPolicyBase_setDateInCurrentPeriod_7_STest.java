package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code setDateInCurrentPeriod(long)} method of
 * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 *
 * The test creates a concrete subclass of the abstract base class, configures a
 * simple daily file name pattern, invokes {@code setDateInCurrentPeriod} with a
 * known timestamp and verifies that the internal {@code dateInCurrentPeriod}
 * field is set to the start of the day (midnight) for that timestamp.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setDateInCurrentPeriod_7_STest {

    /**
     * Concrete implementation of the abstract base class. Only the abstract
     * methods required for compilation are implemented; they are not used by
     * the method under test.
     */
    private static class ConcretePolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public String getCurrentPeriodsFileNamePattern() {
            // the base class stores the pattern in the protected field 'fileNamePattern'
            return fileNamePattern;
        }

        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompressionSuffix() {
            // compression suffix is not relevant for this test
            return fileNamePattern;
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // not needed for the current test
            return false;
        }

        @Override
        public void start() {
            // Initialise the rolling calendar based on the file name pattern.
            // The superclass expects the pattern to contain a %d token.
            this.rc = new RollingCalendar(fileNamePattern, CoreConstants.FULL_DATE_PATTERN);
            super.start();
        }
    }

    @Test
    public void testSetDateInCurrentPeriod() throws Exception {
        // Use UTC to make the test deterministic
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Calendar cal = Calendar.getInstance(utc);
        cal.setLenient(false);

        // 2023‑03‑15 13:45:30.123 UTC
        cal.set(2023, Calendar.MARCH, 15, 13, 45, 30);
        cal.set(Calendar.MILLISECOND, 123);
        long inputTimestamp = cal.getTimeInMillis();

        // Expected start of the same day: 2023‑03‑15 00:00:00.000 UTC
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long expectedStartOfDay = cal.getTimeInMillis();

        // Create the concrete policy and configure a daily pattern
        ConcretePolicy policy = new ConcretePolicy();
        policy.setContext(new ContextBase());               // minimal context
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.txt"); // daily rolling
        policy.start();                                      // initialise internal RollingCalendar

        // Invoke the protected method via reflection
        java.lang.reflect.Method m = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredMethod("setDateInCurrentPeriod", long.class);
        m.setAccessible(true);
        m.invoke(policy, inputTimestamp);

        // Retrieve the private field 'dateInCurrentPeriod' to verify the result
        Field dateField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("dateInCurrentPeriod");
        dateField.setAccessible(true);
        long actual = (Long) dateField.get(policy);

        assertEquals("dateInCurrentPeriod should be truncated to the start of the day",
                expectedStartOfDay, actual);
    }
}
