package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_setDateInCurrentPeriod_7_STest {

    @Test
    public void testSetDateInCurrentPeriod() throws Exception {
        // Fix the JVM default time‑zone to UTC so that the test is deterministic
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // Create a real‑method mock of the abstract class
            TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                    Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

            // Prepare a RollingCalendar that rolls on an hourly basis (pattern "yyyy-MM-dd-HH")
            // Use the constructor that accepts pattern, time‑zone and locale
            RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH", TimeZone.getTimeZone("UTC"), Locale.US);
            // Inject the RollingCalendar into the policy instance
            Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("rc");
            rcField.setAccessible(true);
            rcField.set(policy, rc);

            // Build a timestamp that is not on the hour boundary: 2023‑01‑01 10:15:30.123 UTC
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            cal.set(2023, Calendar.JANUARY, 1, 10, 15, 30);
            cal.set(Calendar.MILLISECOND, 123);
            long ts = cal.getTimeInMillis();

            // Expected start of the current period = 2023‑01‑01 10:00:00.000 UTC
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long expectedStart = cal.getTimeInMillis();

            // Invoke the protected method via reflection
            Method setDateMethod = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getDeclaredMethod("setDateInCurrentPeriod", long.class);
            setDateMethod.setAccessible(true);
            setDateMethod.invoke(policy, ts);

            // Retrieve the value written to the private field dateInCurrentPeriod
            Field dateField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getDeclaredField("dateInCurrentPeriod");
            dateField.setAccessible(true);
            long actualStart = (Long) dateField.get(policy);

            // Verify that the method correctly computed the start of the period
            assertEquals("dateInCurrentPeriod should be the start of the hour period", expectedStart, actualStart);
        } finally {
            // Restore original time‑zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
