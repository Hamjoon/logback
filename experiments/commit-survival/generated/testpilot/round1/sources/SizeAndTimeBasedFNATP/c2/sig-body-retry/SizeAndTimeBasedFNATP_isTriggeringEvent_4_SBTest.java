package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.DefaultInvocationGate;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;

/**
 * Tests for {@link SizeAndTimeBasedFNATP#isTriggeringEvent(File, Object)}.
 */
public class SizeAndTimeBasedFNATP_isTriggeringEvent_4_SBTest {

    /**
     * Verifies both the time‑based and size‑based branches of {@code isTriggeringEvent}.
     * The test uses a concrete subclass that overrides the time‑related hooks so that
     * the logic can be exercised deterministically without depending on the real
     * {@link TimeBasedRollingPolicy} implementation.
     */
    @Test
    public void testIsTriggeringEvent() {
        // -----------------------------------------------------------------
        // 1. Common test data
        // -----------------------------------------------------------------
        final long now = 1_000L;               // simulated current time
        final long nextCheckFuture = 2_000L;   // value that computeNextCheck will return
        final long nextCheckPast = 500L;       // value that forces a time‑based trigger

        // -----------------------------------------------------------------
        // 2. Mock the TimeBasedRollingPolicy and its FileNamePattern
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = Mockito.mock(TimeBasedRollingPolicy.class);
        ch.qos.logback.core.rolling.helper.FileNamePattern mockPattern =
                Mockito.mock(ch.qos.logback.core.rolling.helper.FileNamePattern.class);
        Mockito.when(mockTbrp.getFileNamePattern()).thenReturn(mockPattern);
        Mockito.when(mockPattern.convertMultipleArguments(Mockito.any(), Mockito.anyInt()))
                .thenReturn("rolled.log");

        // -----------------------------------------------------------------
        // 3. Create a testable concrete subclass
        // -----------------------------------------------------------------
        TestSizeAndTimeBasedFNATP fnatp = new TestSizeAndTimeBasedFNATP(mockTbrp);
        fnatp.setCurrentTime(now);
        fnatp.setComputeNextCheckReturn(nextCheckFuture);
        fnatp.setCheckSizeBasedTriggerResult(false); // size branch will return false

        // -----------------------------------------------------------------
        // 4. Exercise the time‑based branch
        // -----------------------------------------------------------------
        fnatp.atomicNextCheck.set(nextCheckPast); // current time >= nextCheck → time trigger
        fnatp.currentPeriodsCounter = 7;          // arbitrary non‑zero value
        boolean timeResult = fnatp.isTriggeringEvent(new File("dummy.log"), new Object());

        // -----------------------------------------------------------------
        // 5. Assertions for the time‑based path
        // -----------------------------------------------------------------
        assertTrue("Time‑based trigger should return true", timeResult);
        assertEquals("atomicNextCheck must be updated with computeNextCheck result",
                nextCheckFuture, fnatp.atomicNextCheck.get());
        assertEquals("elapsedPeriodsFileName must be set from the mocked pattern",
                "rolled.log", fnatp.elapsedPeriodsFileName);
        assertEquals("currentPeriodsCounter must be reset to 0 after a time trigger",
                0, fnatp.currentPeriodsCounter);

        // -----------------------------------------------------------------
        // 6. Exercise the size‑based branch
        // -----------------------------------------------------------------
        fnatp.atomicNextCheck.set(nextCheckFuture); // now < nextCheck → size check
        fnatp.setCheckSizeBasedTriggerResult(true); // make size check return true
        boolean sizeResult = fnatp.isTriggeringEvent(new File("dummy.log"), new Object());

        // -----------------------------------------------------------------
        // 7. Assertions for the size‑based path
        // -----------------------------------------------------------------
        assertTrue("Size‑based trigger should propagate the mocked result", sizeResult);
        // No change to elapsedPeriodsFileName or currentPeriodsCounter is expected
        assertEquals("elapsedPeriodsFileName must stay unchanged after size trigger",
                "rolled.log", fnatp.elapsedPeriodsFileName);
        assertEquals("currentPeriodsCounter must stay at 0 after size trigger",
                0, fnatp.currentPeriodsCounter);
    }

    /**
     * Minimal concrete subclass that lets the test control the time‑related
     * behaviour of {@link SizeAndTimeBasedFNATP}.
     */
    private static class TestSizeAndTimeBasedFNATP extends SizeAndTimeBasedFNATP<Object> {

        private long forcedCurrentTime;
        private long forcedNextCheck;
        private boolean forcedSizeResult;

        TestSizeAndTimeBasedFNATP(TimeBasedRollingPolicy<Object> tbrp) {
            // The protected field in the superclass
            this.tbrp = tbrp;
        }

        /** {@inheritDoc} */
        @Override
        public void setCurrentTime(long now) {
            this.forcedCurrentTime = now;
        }

        public void setComputeNextCheckReturn(long next) {
            this.forcedNextCheck = next;
        }

        public void setCheckSizeBasedTriggerResult(boolean result) {
            this.forcedSizeResult = result;
        }

        /** {@inheritDoc} */
        @Override
        public long getCurrentTime() {
            return forcedCurrentTime;
        }

        /** {@inheritDoc} */
        @Override
        protected long computeNextCheck(long now) {
            return forcedNextCheck;
        }

        /** {@inheritDoc} */
        @Override
        protected void setDateInCurrentPeriod(long now) {
            // No‑op for the test – we only need to avoid NPE.
        }

        /** {@inheritDoc} */
        @Override
        protected boolean checkSizeBasedTrigger(File activeFile, long now) {
            return forcedSizeResult;
        }
    }
}
