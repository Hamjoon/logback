package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_setCurrentTime_8_STest {

    /**
     * Minimal concrete implementation of {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * exposing the protected state needed for the test.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        // expose protected fields via getters for assertions
        long getCurrentTimeField() {
            return this.currentTime;
        }

        long getNextCheckField() {
            return this.nextCheck;
        }

        RollingCalendar getRollingCalendar() {
            return this.rc;
        }

        // -----------------------------------------------------------------
        // Abstract methods – trivial implementations sufficient for the test
        // -----------------------------------------------------------------
        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return null;
        }

        @Override
        public ArchiveRemover getArchiveRemover() {
            return null;
        }

        @Override
        public String getDatePattern() {
            // The pattern must contain a time component so that the next
            // triggering date is not the same as the current time.
            return "yyyy-MM-dd-HH";
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // No actual triggering logic needed for this test.
            return false;
        }
    }

    @Test
    public void testSetCurrentTime() {
        // --------------------------------------------------------------
        // Prepare a policy instance with a deterministic timezone (UTC)
        // --------------------------------------------------------------
        TestPolicy policy = new TestPolicy();
        policy.setContext(new ContextBase());
        policy.setTimeZone(TimeZone.getTimeZone("UTC"));
        // a simple file name pattern that uses the same date pattern as above
        policy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd-HH}.txt", null));
        policy.start();

        // --------------------------------------------------------------
        // Verify that the RollingCalendar has been created
        // --------------------------------------------------------------
        assertNotNull("RollingCalendar should be initialised after start()", policy.getRollingCalendar());

        // --------------------------------------------------------------
        // Use a known epoch (1970‑01‑01 00:00:00 UTC)
        // --------------------------------------------------------------
        long epochMillis = 0L;
        policy.setCurrentTime(epochMillis);

        // --------------------------------------------------------------
        // Assertions on the internal state after setCurrentTime
        // --------------------------------------------------------------
        // 1. currentTime field must be updated
        assertEquals("currentTime should be set to the supplied value", epochMillis, policy.getCurrentTimeField());

        // 2. nextCheck must be the start of the next hour (3600000 ms)
        long expectedNextCheck = 60L * 60 * 1000; // one hour in milliseconds
        assertEquals("nextCheck should point to the next hourly boundary", expectedNextCheck, policy.getNextCheckField());

        // 3. The RollingCalendar should compute the same next triggering date
        long rcNext = policy.getRollingCalendar().getNextTriggeringDate(Instant.ofEpochMilli(epochMillis));
        assertEquals("RollingCalendar's next triggering date must match nextCheck", expectedNextCheck, rcNext);
    }
}
