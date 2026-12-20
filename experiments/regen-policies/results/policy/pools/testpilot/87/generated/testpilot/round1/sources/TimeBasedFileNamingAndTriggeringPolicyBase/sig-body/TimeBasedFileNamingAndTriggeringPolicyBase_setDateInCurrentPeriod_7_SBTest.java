package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.time.Instant;

/**
 * Test for {@link TimeBasedFileNamingAndTriggeringPolicyBase#setDateInCurrentPeriod(long)}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setDateInCurrentPeriod_7_SBTest {

    /**
     * Minimal concrete subclass that exposes the protected {@code setDateInCurrentPeriod}
     * and the {@code dateInCurrentPeriod} field for verification.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public void start() {
            // No‑op for the test
        }

        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            // Not used in this test
            return false;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            // Not used in this test
            return null;
        }

        @Override
        public void rollover() {
            // No‑op for the test
        }

        /** Expose the protected setter as a public method for the test. */
        public void publicSetDateInCurrentPeriod(long timestamp) {
            setDateInCurrentPeriod(timestamp);
        }

        /** Getter for the internal {@code dateInCurrentPeriod} field. */
        public Instant getDateInCurrentPeriod() {
            return this.dateInCurrentPeriod;
        }
    }

    @Test
    public void testSetDateInCurrentPeriod() {
        DummyPolicy policy = new DummyPolicy();

        // Choose a deterministic epoch‑millisecond value.
        long expectedMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z

        // Invoke the method under test.
        policy.publicSetDateInCurrentPeriod(expectedMillis);

        // Verify that the internal Instant was set correctly.
        Instant actualInstant = policy.getDateInCurrentPeriod();
        assertNotNull("dateInCurrentPeriod should not be null after setting", actualInstant);
        assertEquals("The epoch milli of dateInCurrentPeriod should match the supplied timestamp",
                expectedMillis, actualInstant.toEpochMilli());
    }
}
