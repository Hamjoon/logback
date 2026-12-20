package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests the protected {@code setDateInCurrentPeriod(long)} method of
 * {@link TimeBasedFileNamingAndTriggeringPolicyBase}. The test creates a concrete
 * subclass that supplies the minimal abstract contract, configures a daily
 * file‑name pattern, invokes the method via reflection and verifies that the
 * internal {@code dateInCurrentPeriod} field is set to the start of the day
 * (midnight) for the supplied timestamp.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setDateInCurrentPeriod_7_STest {

    @Test
    public void testSetDateInCurrentPeriod() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a minimal concrete subclass of the abstract base class.
        // --------------------------------------------------------------------
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                new TimeBasedFileNamingAndTriggeringPolicyBase<Object>() {

                    @Override
                    public void start() {
                        // No‑op for the test.
                    }

                    @Override
                    public void stop() {
                        // No‑op for the test.
                    }

                    @Override
                    public boolean isStarted() {
                        // Pretend the policy is started.
                        return true;
                    }

                    @Override
                    public String getCurrentPeriodsFileName() {
                        // Not needed for this test.
                        return null;
                    }

                    @Override
                    public String getElapsedPeriodsFileName() {
                        // Not needed for this test.
                        return null;
                    }

                    // The abstract method introduced in the version of Logback
                    // used for the kata.
                    @Override
                    public boolean isTriggeringEvent(File file, Object event) {
                        // Not needed for this test.
                        return false;
                    }
                };

        // --------------------------------------------------------------------
        // 2. Configure a daily rolling pattern. This initialises the internal
        //    RollingCalendar (rc) that is used by setDateInCurrentPeriod().
        // --------------------------------------------------------------------
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
        policy.start(); // ensures internal structures are ready

        // --------------------------------------------------------------------
        // 3. Build a known timestamp: 2023‑01‑15 10:30:45 UTC.
        // --------------------------------------------------------------------
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.JANUARY, 15, 10, 30, 45);
        cal.set(Calendar.MILLISECOND, 0);
        long sampleTimestamp = cal.getTimeInMillis();

        // --------------------------------------------------------------------
        // 4. Invoke the protected method via reflection.
        // --------------------------------------------------------------------
        java.lang.reflect.Method setDateMethod =
                TimeBasedFileNamingAndTriggeringPolicyBase.class
                        .getDeclaredMethod("setDateInCurrentPeriod", long.class);
        setDateMethod.setAccessible(true);
        setDateMethod.invoke(policy, sampleTimestamp);

        // --------------------------------------------------------------------
        // 5. Retrieve the value of the private field dateInCurrentPeriod.
        // --------------------------------------------------------------------
        java.lang.reflect.Field dateField =
                TimeBasedFileNamingAndTriggeringPolicyBase.class
                        .getDeclaredField("dateInCurrentPeriod");
        dateField.setAccessible(true);
        long actualDateInCurrentPeriod = (Long) dateField.get(policy);

        // --------------------------------------------------------------------
        // 6. Compute the expected start‑of‑day (midnight) for the same day.
        // --------------------------------------------------------------------
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long expectedStartOfDay = cal.getTimeInMillis();

        // --------------------------------------------------------------------
        // 7. Verify that the method correctly set the field.
        // --------------------------------------------------------------------
        assertEquals("dateInCurrentPeriod should be the start of the day",
                expectedStartOfDay, actualDateInCurrentPeriod);
    }
}
