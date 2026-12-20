package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Tests {@link TimeBasedFileNamingAndTriggeringPolicyBase#getCurrentPeriodsFileNameWithoutCompressionSuffix()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentPeriodsFileNameWithoutCompressionSuffix_6_STest {

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a concrete policy (TimeBasedRollingPolicy) and configure it
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        // ContextBase implements the Context interface required by setContext()
        policy.setContext(new ContextBase());
        // pattern contains a date token and a compression suffix (.gz)
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz");
        policy.start();                     // initialise internal structures (incl. RollingCalendar)

        // -----------------------------------------------------------------
        // 2. Force the RollingCalendar to a known, deterministic date
        // -----------------------------------------------------------------
        // obtain the (protected) RollingCalendar instance via reflection
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("rc");
        rcField.setAccessible(true);
        RollingCalendar rc = (RollingCalendar) rcField.get(policy);

        // set the calendar to 2023‑01‑10 00:00:00 UTC (any date works, we just need a fixed one)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(Calendar.YEAR, 2023);
        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date fixedDate = cal.getTime();

        // RollingCalendar stores the date in a private field named "dateInCurrentPeriod".
        // We set it via reflection because the public setter is not available in this version.
        Field dateField = RollingCalendar.class.getDeclaredField("dateInCurrentPeriod");
        dateField.setAccessible(true);
        dateField.set(rc, fixedDate);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test (protected, so we use reflection)
        // -----------------------------------------------------------------
        Method getFileNameMethod = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredMethod("getCurrentPeriodsFileNameWithoutCompressionSuffix");
        getFileNameMethod.setAccessible(true);
        String actual = (String) getFileNameMethod.invoke(policy);

        // -----------------------------------------------------------------
        // 4. Verify the result – the compression suffix (.gz) must be stripped
        // -----------------------------------------------------------------
        String expected = "logs/app-2023-01-01.log";
        assertEquals("The generated file name should match the pattern without the compression suffix",
                expected, actual);

        // clean‑up
        policy.stop();
    }
}
