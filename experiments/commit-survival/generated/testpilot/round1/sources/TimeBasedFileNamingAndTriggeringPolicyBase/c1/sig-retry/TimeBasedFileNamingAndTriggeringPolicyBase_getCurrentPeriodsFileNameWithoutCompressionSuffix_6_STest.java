package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.io.File;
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
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy = new TimeBasedFileNamingAndTriggeringPolicyBase<Object>() {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }

            // The version of Logback used in the test suite defines this method
            // with the signature isTriggeringEvent(File, Object).
            @Override public boolean isTriggeringEvent(File file, Object event) { return false; }
        };

        // -----------------------------------------------------------------
        // Initialise the policy with a context.
        // -----------------------------------------------------------------
        policy.setContext(new ContextBase());

        // -----------------------------------------------------------------
        // Set the file‑name pattern (contains a compression suffix ".gz").
        // The setter is not public in the version under test, so we set the
        // underlying field via reflection.
        // -----------------------------------------------------------------
        String pattern = "logs/app-%d{yyyy-MM-dd}.log.gz";
        FileNamePattern fnp = new FileNamePattern(pattern, policy.getContext());

        Field fnpField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("fileNamePattern");
        fnpField.setAccessible(true);
        fnpField.set(policy, fnp);

        // -----------------------------------------------------------------
        // Fix the date that represents the *current* period.
        // -----------------------------------------------------------------
        Calendar cal = Calendar.getInstance();
        cal.set(2023, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date fixedDate = cal.getTime();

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
