package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.time.Instant;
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

        // The abstract method in TriggeringPolicy now has the signature
        // isTriggeringEvent(File, E)
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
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

        // Build a FileNamePattern (the base class only exposes a protected
        // setter that accepts a FileNamePattern instance).
        FileNamePattern fnPattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", mockContext);
        policy.setFileNamePattern(fnPattern);   // protected, but visible in same package
        policy.start();                         // initialises rc and other internals

        // --------------------------------------------------------------------
        // Arrange – set a known current period (2023‑01‑02 00:00:00 UTC).
        // --------------------------------------------------------------------
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.JANUARY, 2, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long currentPeriodMillis = cal.getTimeInMillis();

        // The field is now an Instant (since Logback 1.3+).  Set it directly.
        policy.dateInCurrentPeriod = Instant.ofEpochMilli(currentPeriodMillis);

        // --------------------------------------------------------------------
        // Act – obtain the file name for the elapsed (previous) period.
        // --------------------------------------------------------------------
        String actualFileName = policy.getElapsedPeriodsFileName();

        // --------------------------------------------------------------------
        // Assert – the result must match the file name produced by the same
        // FileNamePattern for the previous period calculated by RollingCalendar.
        // --------------------------------------------------------------------
        RollingCalendar rc = policy.rc; // already initialised by start()
        Instant previousPeriod = rc.getPreviousTriggeringPeriodDate(Instant.ofEpochMilli(currentPeriodMillis));
        String expectedFileName = policy.fileNamePattern.convert(previousPeriod);

        assertEquals("The elapsed‑period file name should correspond to the previous day",
                expectedFileName, actualFileName);
    }
}
