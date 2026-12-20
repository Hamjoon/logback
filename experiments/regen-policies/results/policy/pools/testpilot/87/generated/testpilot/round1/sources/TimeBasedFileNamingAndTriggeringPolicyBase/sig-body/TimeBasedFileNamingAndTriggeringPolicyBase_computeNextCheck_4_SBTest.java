package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;

/**
 * Tests the protected {@code computeNextCheck(long)} method of
 * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_computeNextCheck_4_SBTest {

    /**
     * Simple concrete subclass that exposes {@code computeNextCheck} as a public method.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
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
        assertEquals("computeNextCheck should return the epoch milli of the Instant supplied by RollingCalendar",
                     expectedNextTimestamp, actualNextCheck);
        Mockito.verify(rcMock).getNextTriggeringDate(Instant.ofEpochMilli(inputTimestamp));
    }
}
