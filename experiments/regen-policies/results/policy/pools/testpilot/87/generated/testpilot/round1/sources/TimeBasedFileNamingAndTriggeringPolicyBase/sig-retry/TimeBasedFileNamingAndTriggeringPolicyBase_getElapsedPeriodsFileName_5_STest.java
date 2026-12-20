package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getElapsedPeriodsFileName()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getElapsedPeriodsFileName_5_STest {

    /**
     * A minimal concrete subclass that allows us to set the required state.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        // -----------------------------------------------------------------
        // Expose the protected setters we need for the test
        // -----------------------------------------------------------------
        public void setFileNamePatternPublic(FileNamePattern fnp) {
            super.setFileNamePattern(fnp);
        }

        public void setDateInCurrentPeriodPublic(long epochMillis) {
            super.setDateInCurrentPeriod(epochMillis);
        }

        // -----------------------------------------------------------------
        // Implement the abstract methods required by the base class
        // -----------------------------------------------------------------
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            // Not relevant for this test
            return false;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            // Not used in this test
            return null;
        }
    }

    @Test
    public void testGetElapsedPeriodsFileName() {
        // ------------------------------------------------------------
        // 1. Prepare a mock Context (required by the base class)
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getName()).thenReturn("testContext");

        // ------------------------------------------------------------
        // 2. Create the policy and initialise it
        // ------------------------------------------------------------
        TestPolicy policy = new TestPolicy();
        policy.setContext(mockContext);

        // pattern: daily rollover, UTC timezone is used by the calendar
        String pattern = "log-%d{yyyy-MM-dd}.txt";
        FileNamePattern fnp = new FileNamePattern(pattern, mockContext);
        policy.setFileNamePatternPublic(fnp);

        // ------------------------------------------------------------
        // 3. Set the "current period" to 2023‑01‑02 00:00:00 UTC
        // ------------------------------------------------------------
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2023, Calendar.JANUARY, 2, 0, 0, 0);
        Date currentPeriodStart = cal.getTime();

        // The protected field dateInCurrentPeriod is a long (epoch ms).
        policy.setDateInCurrentPeriodPublic(currentPeriodStart.getTime());

        // ------------------------------------------------------------
        // 4. Invoke the method under test
        // ------------------------------------------------------------
        String elapsedFileName = policy.getElapsedPeriodsFileName();

        // ------------------------------------------------------------
        // 5. Verify that the file name corresponds to the previous day
        // ------------------------------------------------------------
        assertEquals("log-2023-01-01.txt", elapsedFileName);
    }
}
