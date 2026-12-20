package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentPeriodsFileNameWithoutCompressionSuffix_6_SBTest {

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() {
        // Create a minimal concrete instance of the abstract base class
        TimeBasedFileNamingAndTriggeringPolicyBase policy = new TimeBasedFileNamingAndTriggeringPolicyBase() {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }

            // The following abstract methods are not needed for this test,
            // but must be implemented to make the class concrete.
            @Override public String getCurrentPeriodsFileName() { return null; }
            @Override public String getElapsedPeriodsFileName() { return null; }
            @Override public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
                // delegate to the implementation we are testing
                return super.getCurrentPeriodsFileNameWithoutCompressionSuffix();
            }
            @Override public String getElapsedPeriodsFileNameWithoutCompressionSuffix() { return null; }
        };

        // Configure the file‑name pattern (without compression suffix)
        // The pattern uses the %d{yyyy-MM-dd} token which will be replaced by the date.
        policy.fileNamePatternWithoutCompSuffix = new DateTokenConverter("log-%d{yyyy-MM-dd}.txt", false);

        // Set a known date (the epoch) so that the expected output is deterministic.
        policy.dateInCurrentPeriod = new Date(0L); // 1970‑01‑01 00:00:00 UTC

        // Invoke the method under test
        String actual = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // Verify that the pattern was applied correctly.
        assertEquals("log-1970-01-01.txt", actual);
    }
}
