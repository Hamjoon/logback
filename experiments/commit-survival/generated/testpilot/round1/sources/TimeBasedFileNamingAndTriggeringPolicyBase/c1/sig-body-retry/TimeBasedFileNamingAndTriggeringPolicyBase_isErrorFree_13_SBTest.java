package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code isErrorFree()} method of
 * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 *
 * The method simply returns the value of the protected {@code errorFree}
 * field.  To verify this contract we create a concrete subclass that
 * exposes a setter for the field and then assert the returned value.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_isErrorFree_13_SBTest {

    /**
     * Minimal concrete implementation of the abstract base class.
     * Only the abstract methods required for compilation are provided.
     */
    private static class ConcretePolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        /** expose a setter for the protected field so the test can manipulate it */
        void setErrorFree(boolean value) {
            this.errorFree = value;
        }

        // -----------------------------------------------------------------
        // Abstract methods – they are not relevant for the isErrorFree test,
        // so we provide no‑op implementations.
        // -----------------------------------------------------------------
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isTriggeringEvent(File file) {
            return false;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public void setTimeBasedFileNamingAndTriggeringPolicy(TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy) {
            // no‑op
        }

        @Override
        public void setArchiveRemover(ArchiveRemover archiveRemover) {
            // no‑op
        }

        @Override
        public void setDateTokenConverter(DateTokenConverter dateTokenConverter) {
            // no‑op
        }

        @Override
        public void setFileNamePattern(String fileNamePattern) {
            // no‑op
        }

        @Override
        public void setParent(ContextAwareBase parent) {
            // no‑op
        }

        @Override
        public void setRollingCalendar(RollingCalendar rollingCalendar) {
            // no‑op
        }

        @Override
        public void setMaxHistory(int maxHistory) {
            // no‑op
        }

        @Override
        public void setCleanHistoryOnStart(boolean cleanHistoryOnStart) {
            // no‑op
        }

        @Override
        public void setTotalSizeCap(FileSize totalSizeCap) {
            // no‑op
        }

        @Override
        public void setCompressionMode(String compressionMode) {
            // no‑op
        }

        @Override
        public void setFileNamePatternStr(String fileNamePatternStr) {
            // no‑op
        }
    }

    @Test
    public void testIsErrorFree() {
        ConcretePolicy policy = new ConcretePolicy();

        // default state should be true (as per the base class)
        assertTrue("Default errorFree should be true", policy.isErrorFree());

        // set to false and verify
        policy.setErrorFree(false);
        assertFalse("After setting to false, isErrorFree should return false", policy.isErrorFree());

        // set back to true and verify again
        policy.setErrorFree(true);
        assertTrue("After setting back to true, isErrorFree should return true", policy.isErrorFree());
    }
}
