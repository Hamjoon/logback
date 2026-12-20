package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getElapsedPeriodsFileName()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getElapsedPeriodsFileName_5_STest {

    /**
     * Concrete implementation of the abstract base class that provides no‑op
     * implementations for the abstract methods. This allows us to instantiate the
     * class and exercise the protected {@code getElapsedPeriodsFileName()} method.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public long getCurrentPeriodsDate() {
            return 0L;
        }

        @Override
        public boolean isTriggeringEvent(Object event) {
            return false;
        }
    }

    @Test
    public void testGetElapsedPeriodsFileName() {
        // --------------------------------------------------------------------
        // Arrange – create a concrete policy, configure it with a daily pattern,
        // and initialise the internal RollingCalendar.
        // --------------------------------------------------------------------
        TestPolicy policy = new TestPolicy();

        // The base class expects a Context; a mock is sufficient for the test.
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // Use a simple daily pattern so that the previous period is “yesterday”.
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
        policy.start();                     // initialises fileNamePattern and rc

        // --------------------------------------------------------------------
        // Arrange – set a known current period (2023‑01‑02 00:00:00 UTC).
        // --------------------------------------------------------------------
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.JANUARY, 2, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long currentPeriod = cal.getTimeInMillis();

        // The field is protected; the test class is in the same package, so we
        // can assign it directly.
        policy.dateInCurrentPeriod = currentPeriod;

        // --------------------------------------------------------------------
        // Act – obtain the file name for the elapsed (previous) period.
        // --------------------------------------------------------------------
        String actualFileName = policy.getElapsedPeriodsFileName();

        // --------------------------------------------------------------------
        // Assert – the result must match the file name produced by the same
        // FileNamePattern for the previous period calculated by RollingCalendar.
        // --------------------------------------------------------------------
        RollingCalendar rc = policy.rc; // already initialised by start()
        long previousPeriod = rc.getPreviousTriggeringPeriodDate(currentPeriod);
        String expectedFileName = policy.fileNamePattern.convert(previousPeriod);

        assertEquals("The elapsed‑period file name should correspond to the previous day",
                expectedFileName, actualFileName);
    }
}
