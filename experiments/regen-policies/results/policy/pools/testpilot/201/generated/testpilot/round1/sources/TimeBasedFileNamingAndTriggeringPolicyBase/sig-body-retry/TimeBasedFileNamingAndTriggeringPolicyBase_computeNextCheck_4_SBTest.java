package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.time.Instant;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_computeNextCheck_4_SBTest {

    /**
     * Minimal concrete subclass of {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * that only sets up the {@link RollingCalendar}. All abstract methods are stubbed
     * because they are not needed for the {@code computeNextCheck} test.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase {

        TestPolicy() {
            // Use a daily pattern and UTC time‑zone to make the expected value deterministic.
            // The RollingCalendar constructor expects (datePattern, timeZoneId).
            this.rc = new RollingCalendar("yyyy-MM-dd", "UTC");
        }

        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // Not needed for this test.
            return false;
        }
    }

    @Test
    public void testComputeNextCheck() {
        // Given: a timestamp on 2023‑01‑01 10:15:30 UTC
        long timestamp = Instant.parse("2023-01-01T10:15:30Z").toEpochMilli();

        // When: computeNextCheck is invoked
        TestPolicy policy = new TestPolicy();
        long nextCheck = policy.computeNextCheck(timestamp);

        // Then: the next check should be the start of the next day (2023‑01‑02 00:00:00 UTC)
        long expected = Instant.parse("2023-01-02T00:00:00Z").toEpochMilli();
        assertEquals("computeNextCheck should return the start of the next day in UTC", expected, nextCheck);
    }
}
