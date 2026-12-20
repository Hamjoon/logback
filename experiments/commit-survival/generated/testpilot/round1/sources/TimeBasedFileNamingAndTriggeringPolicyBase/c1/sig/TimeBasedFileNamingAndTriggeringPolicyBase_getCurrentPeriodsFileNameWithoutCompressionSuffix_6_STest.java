package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.assertEquals;

/**
 * Tests {@link TimeBasedFileNamingAndTriggeringPolicyBase#getCurrentPeriodsFileNameWithoutCompressionSuffix()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentPeriodsFileNameWithoutCompressionSuffix_6_STest {

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() throws Exception {
        // -----------------------------------------------------------------
        // Create a minimal concrete instance of the abstract base class.
        // -----------------------------------------------------------------
        TimeBasedFileNamingAndTriggeringPolicyBase policy = new TimeBasedFileNamingAndTriggeringPolicyBase() {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        };

        // -----------------------------------------------------------------
        // Initialise the policy with a context and a file‑name pattern that
        // contains a compression suffix (".gz").
        // -----------------------------------------------------------------
        policy.setContext(new ContextBase());
        String pattern = "logs/app-%d{yyyy-MM-dd}.log.gz";
        policy.setFileNamePattern(new FileNamePattern(pattern, policy.getContext()));

        // -----------------------------------------------------------------
        // Fix the date that represents the *current* period.  The method under
        // test uses this date to expand the %d token.
        // -----------------------------------------------------------------
        Calendar cal = Calendar.getInstance();
        cal.set(2023, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date fixedDate = cal.getTime();

        // The field `dateInCurrentPeriod` is protected; set it via reflection.
        Field dateField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("dateInCurrentPeriod");
        dateField.setAccessible(true);
        dateField.set(policy, fixedDate);

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        String actual = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // -----------------------------------------------------------------
        // Verify that the returned file name contains the expanded date and
        // that the compression suffix (".gz") has been stripped.
        // -----------------------------------------------------------------
        assertEquals("logs/app-2023-01-15.log", actual);
    }
}
