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

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#setCurrentTime(long)}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setCurrentTime_8_SBTest {

    /**
     * Minimal concrete subclass that exposes the protected {@code artificialCurrentTime}
     * field via a public accessor.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public boolean isTriggeringEvent(java.io.File activeFile, Object event) {
            // not relevant for this test
            return false;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            // not relevant for this test
            return null;
        }

        @Override
        public void rollover() {
            // not relevant for this test
        }

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // delegate to super
            super.setContext(context);
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        /**
         * Exposes the protected {@code artificialCurrentTime} field.
         */
        public long getArtificialCurrentTime() {
            return this.artificialCurrentTime;
        }
    }

    @Test
    public void testSetCurrentTime() {
        // Arrange
        DummyPolicy policy = new DummyPolicy();
        long expectedTime = 1_617_123_456_789L; // an arbitrary epoch millis value

        // Act
        policy.setCurrentTime(expectedTime);

        // Assert
        assertEquals("The artificialCurrentTime should be set to the value passed to setCurrentTime",
                expectedTime, policy.getArtificialCurrentTime());
    }
}
