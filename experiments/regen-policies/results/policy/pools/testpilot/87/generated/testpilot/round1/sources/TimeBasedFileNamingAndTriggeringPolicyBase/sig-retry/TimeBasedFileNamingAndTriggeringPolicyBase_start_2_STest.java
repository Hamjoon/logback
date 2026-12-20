package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_start_2_STest {

    /**
     * A minimal concrete implementation of the abstract
     * {@link TimeBasedFileNamingAndTriggeringPolicyBase} so that we can
     * instantiate it and invoke {@code start()}.
     */
    private static class MyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        private String fileNamePattern;

        @Override
        public void setFileNamePattern(String fileNamePattern) {
            this.fileNamePattern = fileNamePattern;
        }

        @Override
        public String getFileNamePattern() {
            return this.fileNamePattern;
        }

        // The parent is not needed for this test – provide a no‑op implementation.
        @Override
        public void setParent(RollingFileAppender<Object> parent) {
            // no‑op
        }

        @Override
        public RollingFileAppender<Object> getParent() {
            return null;
        }

        // Required by TriggeringPolicy – not used in this test.
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }

        // Must be public to satisfy the interface contract.
        @Override
        public ArchiveRemover getArchiveRemover() {
            return this.archiveRemover;
        }

        // Expose the protected fields for assertions.
        public DateTokenConverter getDateTokenConverter() {
            return this.dtc;
        }

        public RollingCalendar getRollingCalendar() {
            return this.rc;
        }
    }

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1) Normal start – a valid file name pattern is set.
        // -------------------------------------------------
        MyPolicy policy = new MyPolicy();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.start();

        // The policy should be marked as started.
        assertTrue("Policy should be started when a valid pattern is supplied", policy.isStarted());

        // The internal helpers must have been created.
        assertNotNull("DateTokenConverter must be initialised", policy.getDateTokenConverter());
        assertNotNull("RollingCalendar must be initialised", policy.getRollingCalendar());
        assertNotNull("ArchiveRemover must be initialised", policy.getArchiveRemover());

        // -------------------------------------------------
        // 2) Failure start – no file name pattern supplied.
        // -------------------------------------------------
        MyPolicy badPolicy = new MyPolicy();
        badPolicy.setContext(new ContextBase());
        // deliberately do NOT set a file name pattern.
        badPolicy.start();

        // The policy must refuse to start.
        assertFalse("Policy must not start when fileNamePattern is missing", badPolicy.isStarted());

        // The helpers must remain null because start aborted early.
        assertNull("DateTokenConverter must stay null when start fails", badPolicy.getDateTokenConverter());
        assertNull("RollingCalendar must stay null when start fails", badPolicy.getRollingCalendar());
        assertNull("ArchiveRemover must stay null when start fails", badPolicy.getArchiveRemover());
    }
}
