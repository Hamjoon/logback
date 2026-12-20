package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import ch.qos.logback.core.rolling.RollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@code start()} method of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_start_2_SBTest {

    /**
     * Minimal concrete implementation of the abstract base class that supplies
     * deterministic values for the abstract methods used by {@code start()}.
     */
    static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        long dateInCurrentPeriod;

        @Override
        protected long getCurrentTime() {
            // Fixed timestamp (2021‑01‑01 00:00:00 UTC) for reproducibility
            return 1609459200000L;
        }

        @Override
        protected void setDateInCurrentPeriod(long timestamp) {
            this.dateInCurrentPeriod = timestamp;
        }

        @Override
        protected long computeNextCheck(long timestamp) {
            // Simple next‑check logic – one second later
            return timestamp + 1000L;
        }

        // -----------------------------------------------------------------
        // Boiler‑plate implementations required by the abstract super‑class.
        // They are not exercised by this test.
        // -----------------------------------------------------------------
        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public void rollover() {
            // no‑op
        }

        @Override
        public void setTimeBasedFileNamingAndTriggeringPolicy(
                TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy) {
            // no‑op
        }

        @Override
        public void setParent(RollingPolicy parent) {
            // no‑op
        }

        @Override
        public void setFileNamePattern(FileNamePattern fileNamePattern) {
            // no‑op – the mock TimeBasedRollingPolicy supplies the pattern
        }

        @Override
        public void start() {
            super.start();
        }
    }

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // Set up a Logback context and a realistic FileNamePattern that
        // contains a valid date token.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern(
                "log-%d{yyyy-MM-dd}.txt", context);

        // -----------------------------------------------------------------
        // Mock the TimeBasedRollingPolicy that the base class expects.
        // Only the methods used by start() are stubbed.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = Mockito.mock(TimeBasedRollingPolicy.class);
        Mockito.when(mockTbrp.getFileNamePattern()).thenReturn(fileNamePattern);
        Mockito.when(mockTbrp.getParentsRawFileProperty()).thenReturn(null);

        // -----------------------------------------------------------------
        // Instantiate the concrete test policy, inject the mock, and start it.
        // -----------------------------------------------------------------
        TestPolicy policy = new TestPolicy();
        policy.setContext(context);
        // The field is protected; being in the same package we can set it directly.
        policy.tbrp = mockTbrp;

        policy.start();

        // -----------------------------------------------------------------
        // Verify the side‑effects of a successful start().
        // -----------------------------------------------------------------
        assertNotNull("RollingCalendar (rc) must be initialised", policy.rc);
        assertTrue("atomicNextCheck must be set to a positive value",
                policy.atomicNextCheck.get() > 0);
        assertEquals("dateInCurrentPeriod should reflect the mocked current time",
                1609459200000L, policy.dateInCurrentPeriod);

        // No errors should have been recorded in the context's status manager.
        assertThat("No error status should have been added",
                context.getStatusManager().getCount(), Matchers.is(0));
    }
}
