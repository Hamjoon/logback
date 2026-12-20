package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentTime_9_SBTest {

    /**
     * Minimal concrete subclass of {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * that supplies dummy implementations for the abstract members.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        // expose a setter for the protected field used by getCurrentTime()
        void setArtificialCurrentTime(long time) {
            this.artificialCurrentTime = time;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public ArchiveRemover getArchiveRemover() {
            return null;
        }

        @Override
        public DateTokenConverter getDateTokenConverter() {
            return null;
        }

        @Override
        public RollingCalendar getRollingCalendar() {
            return null;
        }

        @Override
        public int getMaxHistory() {
            return 0;
        }

        @Override
        public String getFileNamePattern() {
            return null;
        }

        @Override
        public void setContext(ch.qos.logback.core.spi.Context context) {
            // no‑op
        }

        @Override
        public void setParent(ch.qos.logback.core.Appender<Object> parent) {
            // no‑op
        }

        @Override
        public void setFileNamePattern(String fileNamePattern) {
            // no‑op
        }

        @Override
        public void setCleanHistoryOnStart(boolean cleanHistoryOnStart) {
            // no‑op
        }

        @Override
        public void setMaxFileSize(String maxFileSize) {
            // no‑op
        }

        @Override
        public void setTotalSizeCap(String totalSizeCap) {
            // no‑op
        }

        @Override
        public void setTimeBasedFileNamingAndTriggeringPolicy(
                TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy) {
            // no‑op
        }

        @Override
        public void setParentFileNamePattern(String parentFileNamePattern) {
            // no‑op
        }

        @Override
        public void setCompressionMode(String compressionMode) {
            // no‑op
        }

        @Override
        public void setMaxHistory(int maxHistory) {
            // no‑op
        }

        @Override
        public void setFileNamePatternAsString(String pattern) {
            // no‑op
        }

        @Override
        public void setFileNamePattern(String pattern) {
            // no‑op
        }

        @Override
        public void setParentFileNamePatternAsString(String pattern) {
            // no‑op
        }

        @Override
        public void setParentFileNamePattern(String pattern) {
            // no‑op
        }

        @Override
        public void setCompressionMode(CoreConstants.CompressionMode mode) {
            // no‑op
        }

        @Override
        public void setMaxFileSize(ch.qos.logback.core.util.FileSize size) {
            // no‑op
        }

        @Override
        public void setTotalSizeCap(ch.qos.logback.core.util.FileSize size) {
            // no‑op
        }
    }

    @Test
    public void testGetCurrentTime() {
        DummyPolicy policy = new DummyPolicy();

        // 1. When no artificial time is set, the method should return the system time.
        long before = System.currentTimeMillis();
        long current = policy.getCurrentTime();
        long after = System.currentTimeMillis();

        assertTrue("Current time should be between the timestamps taken before and after the call",
                current >= before && current <= after);

        // 2. When an artificial time is forced, the method must return that exact value.
        long forcedTime = 123_456_789L;
        policy.setArtificialCurrentTime(forcedTime);
        assertEquals("When artificialCurrentTime is set, getCurrentTime must return it",
                forcedTime, policy.getCurrentTime());
    }
}
