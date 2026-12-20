package ch.qos.logback.core.rolling;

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

/**
 * Test for {@link TimeBasedFileNamingAndTriggeringPolicyBase#setCurrentTime(long)}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setCurrentTime_8_SBTest {

    /**
     * Minimal concrete implementation of the abstract base class that exposes the
     * protected {@code artificialCurrentTime} field and the {@code getCurrentTime()}
     * method for verification.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        // ----------------------------------------------------------------------
        // Boiler‑plate implementations of abstract members – they are not used
        // in this test, so simple stubs are sufficient.
        // ----------------------------------------------------------------------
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
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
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
        public void rollover() {
            // no‑op
        }

        /**
         * The {@link TriggeringPolicy} contract expects a method that receives the
         * active file and the *event* that triggered the logging.  For this test we
         * do not need any real logic, so we simply return {@code false}.
         */
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            return false;
        }

        // ----------------------------------------------------------------------
        // Helper methods to expose protected state for the test.
        // ----------------------------------------------------------------------
        /** Returns the value stored in the protected {@code artificialCurrentTime} field. */
        public long getArtificialCurrentTime() {
            return artificialCurrentTime;
        }

        /** Exposes the protected {@code getCurrentTime()} method. */
        public long publicGetCurrentTime() {
            return super.getCurrentTime();
        }
    }

    @Test
    public void testSetCurrentTime() {
        // Arrange: create the concrete policy instance.
        TestPolicy policy = new TestPolicy();

        // Choose a deterministic timestamp (e.g., 2021‑01‑01 00:00:00 UTC).
        long expectedTimeMillis = 1609459200000L;

        // Act: set the artificial current time.
        policy.setCurrentTime(expectedTimeMillis);

        // Assert: the internal field is updated.
        assertEquals("Artificial current time should be set to the supplied value",
                expectedTimeMillis, policy.getArtificialCurrentTime());

        // Additionally, verify that the protected getCurrentTime() now returns the
        // artificial value (the base implementation falls back to this field).
        assertEquals("getCurrentTime() should return the artificial time after setCurrentTime",
                expectedTimeMillis, policy.publicGetCurrentTime());
    }
}
