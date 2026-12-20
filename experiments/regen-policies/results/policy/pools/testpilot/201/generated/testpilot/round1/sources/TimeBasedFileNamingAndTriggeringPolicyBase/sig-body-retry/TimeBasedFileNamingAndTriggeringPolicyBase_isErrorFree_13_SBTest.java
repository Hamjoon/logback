package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_isErrorFree_13_SBTest {

    /**
     * Minimal concrete subclass that exposes the protected {@code isErrorFree()}
     * method and allows us to manipulate the {@code errorFree} flag.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        // expose the protected method for testing
        public boolean exposeIsErrorFree() {
            return isErrorFree();
        }

        // allow the test to change the flag
        public void setErrorFreeFlag(boolean flag) {
            this.errorFree = flag;
        }

        // -----------------------------------------------------------------
        // Implement the abstract methods required by the base class.
        // The implementations are trivial because they are not relevant
        // for the {@code isErrorFree()} test.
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
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return "dummy-%d{yyyy-MM-dd}.log";
        }

        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompressionSuffix() {
            return "dummy-%d{yyyy-MM-dd}.log";
        }

        @Override
        public void setContext(Context context) {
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
        public void setRollingCalendar(RollingCalendar rollingCalendar) {
            // no‑op
        }

        @Override
        public void setFileNamePattern(String fileNamePattern) {
            // no‑op
        }

        @Override
        public void setParentFileNamePattern(String parentFileNamePattern) {
            // no‑op
        }

        @Override
        public void setParentRawFileNamePattern(String parentRawFileNamePattern) {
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
        public void setTotalSizeCap(FileSize totalSizeCap) {
            // no‑op
        }

        @Override
        public void setCleanHistoryOnStart(boolean cleanHistoryOnStart) {
            // no‑op
        }

        @Override
        public void setTimeBasedFileNamingAndTriggeringPolicy(
                TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy) {
            // no‑op
        }

        @Override
        public void setFileNamePatternAsString(String pattern) {
            // no‑op
        }

        @Override
        public void setParentFileNamePatternAsString(String pattern) {
            // no‑op
        }

        @Override
        public void setParentRawFileNamePatternAsString(String pattern) {
            // no‑op
        }

        @Override
        public void setCompressionModeAsString(String mode) {
            // no‑op
        }

        @Override
        public void setMaxHistoryAsString(String maxHistory) {
            // no‑op
        }

        @Override
        public void setTotalSizeCapAsString(String size) {
            // no‑op
        }

        @Override
        public void setCleanHistoryOnStartAsString(String clean) {
            // no‑op
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // Not relevant for this test – simply return false.
            return false;
        }
    }

    @Test
    public void testIsErrorFree() {
        DummyPolicy policy = new DummyPolicy();

        // By default the base class sets errorFree to true.
        assertTrue("Policy should be error‑free after construction", policy.exposeIsErrorFree());

        // Flip the flag to false and verify the method reflects the change.
        policy.setErrorFreeFlag(false);
        assertFalse("Policy should report not error‑free after flag is cleared", policy.exposeIsErrorFree());

        // Restore to true and verify again.
        policy.setErrorFreeFlag(true);
        assertTrue("Policy should report error‑free after flag is restored", policy.exposeIsErrorFree());
    }
}
