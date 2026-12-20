package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.io.File;

/**
 * Tests the protected {@code computeNextCheck(long)} method of
 * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_computeNextCheck_4_SBTest {

    /**
     * Simple concrete subclass that exposes {@code computeNextCheck} as a public method.
     * The abstract methods required by {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * are implemented with trivial stubs because they are irrelevant for this test.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        /** Stub implementation – not used in this test. */
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }

        /** Stub implementation – not used in this test. */
        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return "unusedPattern";
        }

        /** Exposes the protected {@code computeNextCheck} method for testing. */
        public long publicComputeNextCheck(long timestamp) {
            return computeNextCheck(timestamp);
        }
    }

    @Test
    public void testComputeNextCheck() {
        // Arrange
        long inputTimestamp = 1609459200000L; // 2021-01-01T00:00:00Z
        long expectedNextTimestamp = 1609545600000L; // 2021-01-02T00:00:00Z

        RollingCalendar rcMock = Mockito.mock(RollingCalendar.class);
        Mockito.when(rcMock.getNextTriggeringDate(Instant.ofEpochMilli(inputTimestamp)))
               .thenReturn(Instant.ofEpochMilli(expectedNextTimestamp));

        TestPolicy policy = new TestPolicy();
        // The field {@code rc} is protected in the base class, so we can set it directly.
        policy.rc = rcMock;

        // Act
        long actualNextCheck = policy.publicComputeNextCheck(inputTimestamp);

        // Assert
        assertEquals(
                "computeNextCheck should return the epoch milli of the Instant supplied by RollingCalendar",
                expectedNextTimestamp,
                actualNextCheck);
        Mockito.verify(rcMock).getNextTriggeringDate(Instant.ofEpochMilli(inputTimestamp));
    }
}
