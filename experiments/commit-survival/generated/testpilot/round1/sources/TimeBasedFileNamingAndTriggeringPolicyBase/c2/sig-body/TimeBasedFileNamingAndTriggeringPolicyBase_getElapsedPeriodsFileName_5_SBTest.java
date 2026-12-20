package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_getElapsedPeriodsFileName_5_SBTest {

    /**
     * Minimal concrete subclass of {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * that exposes a setter for the protected {@code elapsedPeriodsFileName} field.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        void setElapsedPeriodsFileName(String name) {
            this.elapsedPeriodsFileName = name;
        }

        // -----------------------------------------------------------------
        // The following methods are abstract in the base class. For the purpose
        // of this test they can be no‑ops or return dummy values.
        // -----------------------------------------------------------------
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // no‑op
        }

        @Override
        public void setFileNamePattern(String pattern) {
            // no‑op
        }

        @Override
        public String getFileNamePattern() {
            return null;
        }

        @Override
        public void setParent(ch.qos.logback.core.rolling.RollingFileAppender<Object> parent) {
            // no‑op
        }

        @Override
        public void setArchiveRemover(ArchiveRemover archiveRemover) {
            // no‑op
        }

        @Override
        public void setDateTokenConverter(DateTokenConverter dtc) {
            // no‑op
        }

        @Override
        public void setRollingCalendar(RollingCalendar rc) {
            // no‑op
        }

        @Override
        public void setMaxHistory(int maxHistory) {
            // no‑op
        }

        @Override
        public void setTotalSizeCap(ch.qos.logback.core.util.FileSize size) {
            // no‑op
        }
    }

    @Test
    public void testGetElapsedPeriodsFileName() {
        TestPolicy policy = new TestPolicy();

        // By default the field should be null
        assertNull("elapsedPeriodsFileName should be null before being set", policy.getElapsedPeriodsFileName());

        // Set a known value and verify the getter returns it unchanged
        String expected = "app-log-2023-01-01.0";
        policy.setElapsedPeriodsFileName(expected);
        assertEquals("Getter should return the value that was set", expected, policy.getElapsedPeriodsFileName());
    }
}
