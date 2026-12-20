package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_computeNextCheck_4_STest {

    /**
     * Verify that {@code computeNextCheck(long)} correctly computes the start of the next
     * daily period when the file name pattern contains a daily date token.
     *
     * The test forces the JVM default time‑zone to UTC to make the expected value
     * deterministic.
     */
    @Test
    public void testComputeNextCheck() {
        // Force UTC so that the calculation is independent of the machine's local TZ
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // Minimal concrete subclass – only the abstract methods required for compilation
            MyPolicy policy = new MyPolicy();

            // Daily rolling pattern
            policy.setPattern("log-%d{yyyy-MM-dd}.txt");

            // 2023‑03‑15T10:30:45Z
            long now = ZonedDateTime.of(2023, 3, 15, 10, 30, 45, 0, ZoneOffset.UTC)
                                    .toInstant()
                                    .toEpochMilli();

            // Expected next check: start of the next day → 2023‑03‑16T00:00:00Z
            long expectedNext = Instant.parse("2023-03-16T00:00:00Z").toEpochMilli();

            long actualNext = policy.computeNextCheck(now);
            assertEquals("Next check should be the start of the following day (UTC)",
                         expectedNext, actualNext);

            // Edge case: timestamp exactly at midnight should roll to the next day
            long midnight = Instant.parse("2023-03-16T00:00:00Z").toEpochMilli();
            long expectedAfterMidnight = Instant.parse("2023-03-17T00:00:00Z").toEpochMilli();
            long actualAfterMidnight = policy.computeNextCheck(midnight);
            assertEquals("Midnight timestamp should roll to the next day's midnight",
                         expectedAfterMidnight, actualAfterMidnight);
        } finally {
            // Restore original time‑zone to avoid side effects on other tests
            TimeZone.setDefault(originalTZ);
        }
    }

    /**
     * Simple concrete implementation of the abstract base class.
     * Only the methods required for the test are implemented.
     */
    private static class MyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        // expose the protected setFileNamePattern method with a public wrapper
        public void setPattern(String pattern) {
            // the superclass method is public in recent Logback versions;
            // if it is protected in the version used, this call still works.
            setFileNamePattern(pattern);
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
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
            // Not needed for this test
            return false;
        }

        @Override
        public void start() {
            // No-op for the test
        }

        @Override
        public void stop() {
            // No-op for the test
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }
}
