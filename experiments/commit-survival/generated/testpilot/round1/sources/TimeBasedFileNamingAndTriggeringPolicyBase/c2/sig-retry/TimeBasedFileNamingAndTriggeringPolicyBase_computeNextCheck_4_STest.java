package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.io.File;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code computeNextCheck(long)} method of
 * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 *
 * The test creates a concrete subclass that exposes the method, configures a
 * daily rolling pattern (yyyy‑MM‑dd) and verifies that the next check time is
 * the start of the following day (midnight) in UTC.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_computeNextCheck_4_STest {

    /**
     * Concrete subclass exposing {@code computeNextCheck} as a public method.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        // Minimal implementations of abstract members – they are not used in this test.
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

        // Newer Logback versions define this method with a File argument.
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            return false;
        }

        // Helper to call the protected method.
        public long publicComputeNextCheck(long timestamp) {
            return computeNextCheck(timestamp);
        }
    }

    @Test
    public void testComputeNextCheck() {
        // Preserve the original default time‑zone and force UTC for deterministic results.
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // -----------------------------------------------------------------
            // Arrange
            // -----------------------------------------------------------------
            ContextBase context = new ContextBase();

            TestPolicy policy = new TestPolicy();
            policy.setContext(context);
            // The base class expects a {@link FileNamePattern} instance.
            policy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context));

            // 2023‑01‑01 10:15:30 UTC
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            cal.set(2023, Calendar.JANUARY, 1, 10, 15, 30);
            cal.set(Calendar.MILLISECOND, 0);
            long currentTimestamp = cal.getTimeInMillis();

            // Expected: 2023‑01‑02 00:00:00 UTC
            cal.set(2023, Calendar.JANUARY, 2, 0, 0, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long expectedNextCheck = cal.getTimeInMillis();

            // -----------------------------------------------------------------
            // Act
            // -----------------------------------------------------------------
            long actualNextCheck = policy.publicComputeNextCheck(currentTimestamp);

            // -----------------------------------------------------------------
            // Assert
            // -----------------------------------------------------------------
            assertEquals(
                    "The computed next check should be the start of the next day",
                    expectedNextCheck,
                    actualNextCheck
            );
        } finally {
            // Restore the original default time‑zone to avoid side effects on other tests.
            TimeZone.setDefault(originalTZ);
        }
    }
}
