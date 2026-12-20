package ch.qos.logback.core.rolling.helper;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@code clean(Instant)} method of {@link TimeBasedArchiveRemover}.
 */
public class TimeBasedArchiveRemover_clean_2_SBDTest {

    @Test
    public void testClean() {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        Instant now = Instant.ofEpochMilli(123_456_789L);

        // Mock the RollingCalendar used by the remover.
        RollingCalendar rcMock = Mockito.mock(RollingCalendar.class);
        Mockito.when(rcMock.getEndOfNextNthPeriod(now, 5))
               .thenReturn(Instant.ofEpochMilli(5_000L));
        Mockito.when(rcMock.getEndOfNextNthPeriod(now, 4))
               .thenReturn(Instant.ofEpochMilli(4_000L));
        Mockito.when(rcMock.getEndOfNextNthPeriod(now, 3))
               .thenReturn(Instant.ofEpochMilli(3_000L));

        // Mock the FileNamePattern required by the constructor.
        FileNamePattern fnpMock = Mockito.mock(FileNamePattern.class);

        // Capture calls to cleanPeriod.
        List<Instant> cleanedInstants = new ArrayList<>();

        // Capture the info message emitted when more than one period has elapsed.
        final String[] infoMessage = new String[1];

        // Create a concrete instance of TimeBasedArchiveRemover with the
        // behaviour we need for the test.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnpMock, rcMock) {

            @Override
            protected int computeElapsedPeriodsSinceLastClean(long nowInMillis) {
                // Simulate that three periods have elapsed.
                return 3;
            }

            @Override
            protected int getPeriodOffsetForDeletionTarget() {
                // Base offset used in the loop.
                return 5;
            }

            @Override
            public void cleanPeriod(Instant instant) {
                // Record each instant that would be cleaned.
                cleanedInstants.add(instant);
            }

            @Override
            public void addInfo(String msg) {
                // Capture the informational message.
                infoMessage[0] = msg;
            }

            // Expose the protected 'lastHeartBeat' field for verification.
            public long getLastHeartBeat() {
                return this.lastHeartBeat;
            }
        };

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        remover.clean(now);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // 1. The heartbeat must be updated to the supplied instant.
        assertEquals(now.toEpochMilli(), remover.getLastHeartBeat());

        // 2. Because more than one period elapsed, an info message should be logged.
        assertThat(infoMessage[0], Matchers.containsString("Multiple periods"));

        // 3. cleanPeriod must have been called three times with the correct Instants,
        //    in the order dictated by the loop (offsets 5, 4, 3).
        assertThat(cleanedInstants, Matchers.contains(
                Instant.ofEpochMilli(5_000L),
                Instant.ofEpochMilli(4_000L),
                Instant.ofEpochMilli(3_000L)
        ));
    }
}
