package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.time.Instant;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_setCurrentTime_8_STest {

    /**
     * Minimal concrete subclass that exposes the protected state of
     * {@link TimeBasedFileNamingAndTriggeringPolicyBase} for testing purposes.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase {

        private String fileNamePattern;

        // ---------------------------------------------------------------------
        // Boiler‑plate implementations of the abstract API
        // ---------------------------------------------------------------------
        @Override
        public String getActiveFileName() {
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
        public void setFileNamePattern(String pattern) {
            this.fileNamePattern = pattern;
        }

        @Override
        public String getFileNamePattern() {
            return this.fileNamePattern;
        }

        // ---------------------------------------------------------------------
        // Required by TriggeringPolicy
        // ---------------------------------------------------------------------
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // For the purpose of this test we never trigger based on an event.
            return false;
        }

        // ---------------------------------------------------------------------
        // Helper accessors for the test
        // ---------------------------------------------------------------------
        @Override
        public long getCurrentTime() {
            return this.currentTime;
        }

        public RollingCalendar getRollingCalendar() {
            return this.rc;
        }
    }

    @Test
    public void testSetCurrentTime() {
        // Arrange – create a policy, give it a context and a simple pattern
        TestPolicy policy = new TestPolicy();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");

        // Act – set the current time to the epoch (0L)
        policy.setCurrentTime(0L);

        // Assert – the internal currentTime field must reflect the value we set
        assertEquals("currentTime should be set to the supplied value", 0L, policy.getCurrentTime());

        // The RollingCalendar should have been lazily instantiated
        RollingCalendar rc = policy.getRollingCalendar();
        assertNotNull("RollingCalendar should be created on first setCurrentTime call", rc);

        // The next triggering date must be *after* the supplied time (i.e. > 0)
        long nextTrigger = rc.getNextTriggeringDate(Instant.ofEpochMilli(0L)).toEpochMilli();
        assertTrue("Next triggering date must be after the current time", nextTrigger > 0L);

        // Act – change the time again and verify the field updates
        long later = 1_600_000_000_000L; // an arbitrary later timestamp
        policy.setCurrentTime(later);
        assertEquals("currentTime should be updated to the new value", later, policy.getCurrentTime());

        // The RollingCalendar instance should stay the same (no recreation)
        assertSame("RollingCalendar instance should be reused", rc, policy.getRollingCalendar());

        // And the next trigger for the later time must also be after that time
        long laterNext = rc.getNextTriggeringDate(Instant.ofEpochMilli(later)).toEpochMilli();
        assertTrue("Next triggering date for later time must be after that time", laterNext > later);
    }
}
