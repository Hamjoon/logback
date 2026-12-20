package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * Test for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getElapsedPeriodsFileName()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getElapsedPeriodsFileName_5_STest {

    /**
     * Concrete subclass that only implements the abstract members required for the test.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public String getCurrentPeriodsFileName() {
            // Not needed for this test
            return null;
        }

        @Override
        public void start() {
            // No‑op for test
        }

        @Override
        public void stop() {
            // No‑op for test
        }

        /** Helper to inject a mocked {@link RollingCalendar}. */
        void setRollingCalendar(RollingCalendar rc) {
            this.rc = rc;
        }
    }

    @Test
    public void testGetElapsedPeriodsFileName() {
        // Arrange ------------------------------------------------------------
        TestPolicy policy = new TestPolicy();

        // Use a simple pattern that includes a date token.
        String pattern = "log-%d{yyyy-MM-dd}.txt";
        policy.setFileNamePattern(pattern);

        // Mock RollingCalendar so that it returns a known previous period date.
        RollingCalendar mockRc = Mockito.mock(RollingCalendar.class);
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date previousPeriodDate = cal.getTime();

        Mockito.when(mockRc.getPreviousTriggeringPeriodDate(Mockito.any(Date.class)))
               .thenReturn(previousPeriodDate);

        // Inject the mock into the policy.
        policy.setRollingCalendar(mockRc);

        // Act ----------------------------------------------------------------
        String elapsedFileName = policy.getElapsedPeriodsFileName();

        // Assert -------------------------------------------------------------
        // Expected file name according to the pattern and the mocked date.
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String expected = "log-" + sdf.format(previousPeriodDate) + ".txt";

        assertEquals("The elapsed periods file name should be derived from the mocked previous period date",
                     expected, elapsedFileName);
    }
}
