package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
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

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // Not needed for this test
            return false;
        }

        /** Helper to inject a mocked {@link RollingCalendar}. */
        void setRollingCalendar(RollingCalendar rc) {
            this.rc = rc;
        }

        /** Expose the protected setter for the file name pattern. */
        void setFileNamePatternPublic(String pattern) {
            super.setFileNamePattern(pattern);
        }
    }

    /**
     * Minimal {@link RollingCalendar} implementation that returns a fixed previous
     * triggering period date. All other abstract methods are given trivial
     * implementations because they are not used by the method under test.
     */
    private static class FixedRollingCalendar extends RollingCalendar {

        private final Date previousDate;

        FixedRollingCalendar(Date previousDate) {
            this.previousDate = previousDate;
        }

        @Override
        public Date getPreviousTriggeringPeriodDate(Date now) {
            // Return the fixed date irrespective of the current time.
            return previousDate;
        }

        // -----------------------------------------------------------------
        // The following methods are abstract in the real Logback source.
        // They are implemented with simple, deterministic behaviour
        // because the test does not depend on them.
        // -----------------------------------------------------------------
        @Override
        public Date getCurrentPeriodDate(Date now) {
            return now;
        }

        @Override
        public Date getNextTriggeringPeriod(Date now) {
            return now;
        }

        @Override
        public long getNextTriggeringPeriod(Date now, int n) {
            return now.getTime();
        }

        @Override
        public int getPeriodicity() {
            return 0;
        }

        @Override
        public String getPeriodicityType() {
            return "UNKNOWN";
        }
    }

    @Test
    public void testGetElapsedPeriodsFileName() {
        // Arrange ------------------------------------------------------------
        TestPolicy policy = new TestPolicy();

        // Use a simple pattern that includes a date token.
        String pattern = "log-%d{yyyy-MM-dd}.txt";
        policy.setFileNamePatternPublic(pattern);

        // Fixed previous period date (2023‑01‑01).
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date previousPeriodDate = cal.getTime();

        // Inject a RollingCalendar that always returns the fixed date.
        FixedRollingCalendar fixedRc = new FixedRollingCalendar(previousPeriodDate);
        policy.setRollingCalendar(fixedRc);

        // Act ----------------------------------------------------------------
        String elapsedFileName = policy.getElapsedPeriodsFileName();

        // Assert -------------------------------------------------------------
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String expected = "log-" + sdf.format(previousPeriodDate) + ".txt";

        assertEquals("The elapsed periods file name should be derived from the mocked previous period date",
                     expected, elapsedFileName);
    }
}
