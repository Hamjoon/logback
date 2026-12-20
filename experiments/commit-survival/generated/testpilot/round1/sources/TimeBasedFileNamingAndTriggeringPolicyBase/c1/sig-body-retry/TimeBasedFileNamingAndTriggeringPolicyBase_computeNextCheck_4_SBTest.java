package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_computeNextCheck_4_SBTest {

    @Test
    public void testComputeNextCheck() throws Exception {
        // Create a real RollingCalendar that rolls on a daily basis (pattern "yyyy-MM-dd")
        // Note: the constructor expects (pattern, TimeZone, Locale)
        RollingCalendar rc = new RollingCalendar(
                "yyyy-MM-dd",
                TimeZone.getTimeZone("UTC"),
                Locale.US);

        // Create a spy of the abstract class that will call real methods
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // Inject the RollingCalendar into the protected field 'rc' via reflection
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(policy, rc);

        // Choose a timestamp that is not at the boundary of a day
        Instant instant = Instant.parse("2023-01-01T10:15:30Z");
        long timestamp = instant.toEpochMilli();

        // Expected next check is the start of the next day (2023‑01‑02T00:00:00Z)
        Date expectedDate = rc.getNextTriggeringDate(Date.from(instant));
        long expected = expectedDate.getTime();

        // Invoke the method under test
        long actual = policy.computeNextCheck(timestamp);

        // Verify that the computed value matches the expected one
        assertEquals("computeNextCheck should return the start of the next period", expected, actual);
    }
}
