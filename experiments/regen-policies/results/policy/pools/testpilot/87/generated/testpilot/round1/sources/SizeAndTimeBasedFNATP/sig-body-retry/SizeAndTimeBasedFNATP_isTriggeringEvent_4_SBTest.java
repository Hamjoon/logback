package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.DefaultInvocationGate;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;

import java.io.File;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_isTriggeringEvent_4_SBTest {

    /**
     * Tests the two logical branches of {@link SizeAndTimeBasedFNATP#isTriggeringEvent(File, Object)}:
     * <ul>
     *   <li>time‑based rollover when the current time is greater than or equal to the next scheduled check</li>
     *   <li>size‑based rollover when the time condition is not met and the size check returns {@code true}</li>
     * </ul>
     */
    @Test
    public void testIsTriggeringEvent() {
        // -----------------------------------------------------------------
        // 1. Time‑based trigger
        // -----------------------------------------------------------------
        TestFNATP timeBased = new TestFNATP();
        // schedule next check at 1 000 ms, current time is 2 000 ms → time trigger
        timeBased.setAtomicNextCheck(1_000L);
        timeBased.currentTime = 2_000L;
        timeBased.nextCheck = 3_000L; // value returned by computeNextCheck
        timeBased.sizeTriggerResult = false; // should be ignored

        boolean timeResult = timeBased.isTriggeringEvent(new File("dummy.log"), null);
        assertTrue("Expected time‑based trigger to return true", timeResult);
        assertEquals("Atomic next check should have been updated to the value returned by computeNextCheck",
                3_000L, timeBased.atomicNextCheck.get());

        // -----------------------------------------------------------------
        // 2. Size‑based trigger (time condition not satisfied)
        // -----------------------------------------------------------------
        TestFNATP sizeBased = new TestFNATP();
        // schedule next check far in the future, current time is earlier → no time trigger
        sizeBased.setAtomicNextCheck(5_000L);
        sizeBased.currentTime = 2_000L;
        sizeBased.nextCheck = 0L; // irrelevant for this branch
        sizeBased.sizeTriggerResult = true; // size check should cause a trigger

        boolean sizeResult = sizeBased.isTriggeringEvent(new File("dummy.log"), null);
        assertTrue("Expected size‑based trigger to return true", sizeResult);
        assertEquals("Atomic next check must remain unchanged when size‑based trigger fires",
                5_000L, sizeBased.atomicNextCheck.get());
    }

    /**
     * Minimal concrete implementation of {@link SizeAndTimeBasedFNATP} that allows us
     * to control the behaviour of the abstract methods used by {@code isTriggeringEvent}.
     */
    private static class TestFNATP extends SizeAndTimeBasedFNATP<Object> {

        // controllable fields used by the overridden methods
        long currentTime;
        long nextCheck;
        boolean sizeTriggerResult;

        // expose the protected atomicNextCheck for test manipulation
        void setAtomicNextCheck(long value) {
            this.atomicNextCheck.set(value);
        }

        // -----------------------------------------------------------------
        // Overrides required by SizeAndTimeBasedFNATP
        // -----------------------------------------------------------------
        @Override
        public long getCurrentTime() {
            return currentTime;
        }

        @Override
        protected long computeNextCheck(long now) {
            // simply return the pre‑configured value
            return nextCheck;
        }

        @Override
        protected void setDateInCurrentPeriod(long now) {
            // No‑op for the test – we are not interested in date handling here.
        }

        @Override
        protected boolean checkSizeBasedTrigger(File activeFile, long now) {
            // Return the pre‑configured result to simulate size‑based logic.
            return sizeTriggerResult;
        }

        // -----------------------------------------------------------------
        // Stub implementations of the many methods required by the
        // TimeBasedFileNamingAndTriggeringPolicy interface.
        // -----------------------------------------------------------------
        @Override
        public void start() {
            // No‑op
        }

        @Override
        public void stop() {
            // No‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // No‑op
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void setInvocationGate(InvocationGate gate) {
            // No‑op
        }

        @Override
        public InvocationGate getInvocationGate() {
            return new DefaultInvocationGate();
        }

        @Override
        public void setMaxFileSize(FileSize maxFileSize) {
            // No‑op
        }

        @Override
        public FileSize getMaxFileSize() {
            return null;
        }

        @Override
        public void setTimeBasedFileNamingAndTriggeringPolicy(TimeBasedFileNamingAndTriggeringPolicy<Object> tbrp) {
            // No‑op
        }

        @Override
        public TimeBasedFileNamingAndTriggeringPolicy<Object> getTimeBasedFileNamingAndTriggeringPolicy() {
            return null;
        }

        @Override
        public void setCompressionMode(CompressionMode compressionMode) {
            // No‑op
        }

        @Override
        public CompressionMode getCompressionMode() {
            return null;
        }

        @Override
        public void setArchiveRemover(ArchiveRemover archiveRemover) {
            // No‑op
        }

        @Override
        public ArchiveRemover getArchiveRemover() {
            return null;
        }

        @Override
        public void setFileNamePattern(String fileNamePattern) {
            // No‑op
        }

        @Override
        public String getFileNamePattern() {
            return null;
        }

        @Override
        public void setCleanHistoryOnStart(boolean cleanHistoryOnStart) {
            // No‑op
        }

        @Override
        public boolean isCleanHistoryOnStart() {
            return false;
        }

        @Override
        public void setMaxHistory(int maxHistory) {
            // No‑op
        }

        @Override
        public int getMaxHistory() {
            return 0;
        }

        @Override
        public void setTotalSizeCap(FileSize totalSizeCap) {
            // No‑op
        }

        @Override
        public FileSize getTotalSizeCap() {
            return null;
        }

        @Override
        public void setParentRollingPolicy(RollingPolicy parentRollingPolicy) {
            // No‑op
        }

        @Override
        public RollingPolicy getParentRollingPolicy() {
            return null;
        }

        @Override
        public void setParentFileNamePattern(String parentFileNamePattern) {
            // No‑op
        }

        @Override
        public String getParentFileNamePattern() {
            return null;
        }

        @Override
        public void setParentFileNamePatternWithoutCompSuffix(String parentFileNamePatternWithoutCompSuffix) {
            // No‑op
        }

        @Override
        public String getParentFileNamePatternWithoutCompSuffix() {
            return null;
        }

        @Override
        public void setParentFileNamePatternWithoutCompSuffix(String parentFileNamePatternWithoutCompSuffix, boolean isCompSuffix) {
            // No‑op
        }

        @Override
        public void setParentFileNamePattern(String parentFileNamePattern, boolean isCompSuffix) {
            // No‑op
        }

        @Override
        public void setParentFileNamePatternWithoutCompSuffix(String parentFileNamePatternWithoutCompSuffix, boolean isCompSuffix, boolean isParent) {
            // No‑op
        }

        @Override
        public void setParentFileNamePattern(String parentFileNamePattern, boolean isCompSuffix, boolean isParent) {
            // No‑op
        }

        @Override
        public void setParentFileNamePatternWithoutCompSuffix(String parentFileNamePatternWithoutCompSuffix, boolean isCompSuffix, boolean isParent, boolean isParentFileNamePattern) {
            // No‑op
        }

        @Override
        public void setParentFileNamePattern(String parentFileNamePattern, boolean isCompSuffix, boolean isParent, boolean isParentFileNamePattern) {
            // No‑op
        }

        @Override
        public void setParentFileNamePatternWithoutCompSuffix(String parentFileNamePatternWithoutCompSuffix, boolean isCompSuffix, boolean isParent, boolean isParentFileNamePattern, boolean isParentFileNamePatternCompSuffix) {
            // No‑op
        }

        @Override
        public void setParentFileNamePattern(String parentFileNamePattern, boolean isCompSuffix, boolean isParent, boolean isParentFileNamePattern, boolean isParentFileNamePatternCompSuffix) {
            // No‑op
        }

        @Override
        public void setParentFileNamePatternWithoutCompSuffix(String parentFileNamePatternWithoutCompSuffix, boolean isCompSuffix, boolean isParent, boolean isParentFileNamePattern, boolean isParentFileNamePatternCompSuffix, boolean isParentFileNamePatternCompSuffix2) {
            // No‑op
        }

        @Override
        public void setParentFileNamePattern(String parentFileNamePattern, boolean isCompSuffix, boolean isParent, boolean isParentFileNamePattern, boolean isParentFileNamePatternCompSuffix, boolean isParentFileNamePatternCompSuffix2) {
            // No‑op
        }
    }
}
