package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.FileNamePattern;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.time.Instant;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class TimeBasedArchiveRemover_clean_2_SBTest {

    @Test
    public void testClean() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // The instant we pass to clean()
        Instant now = Instant.ofEpochMilli(5_000L);

        // Mock the collaborators required by the constructor
        FileNamePattern fileNamePatternMock = mock(FileNamePattern.class);
        RollingCalendar rcDummy = mock(RollingCalendar.class); // placeholder, will be replaced

        // Create a real remover and spy on it so we can stub/verify protected methods
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePatternMock, rcDummy);
        TimeBasedArchiveRemover spyRemover = Mockito.spy(remover);

        // Stub the period‑calculation helpers
        // We want 2 periods to be processed
        doReturn(2).when(spyRemover).computeElapsedPeriodsSinceLastClean(anyLong());
        // The deletion target offset (the “current” period) is 3
        doReturn(3).when(spyRemover).getPeriodOffsetForDeletionTarget();

        // Mock the RollingCalendar used inside the remover
        RollingCalendar rcMock = mock(RollingCalendar.class);
        // For any call to getEndOfNextNthPeriod(now, offset) return an Instant whose epoch‑millis
        // is offset * 1_000 (deterministic value we can assert on)
        when(rcMock.getEndOfNextNthPeriod(eq(now), anyInt()))
                .thenAnswer(invocation -> {
                    int offset = invocation.getArgument(1);
                    return Instant.ofEpochMilli(offset * 1_000L);
                });

        // Inject the mock RollingCalendar into the spy (the field is protected)
        Field rcField = TimeBasedArchiveRemover.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(spyRemover, rcMock);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        spyRemover.clean(now);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Verify that computeElapsedPeriodsSinceLastClean was called with the correct now‑millis
        verify(spyRemover).computeElapsedPeriodsSinceLastClean(eq(now.toEpochMilli()));

        // Verify that getEndOfNextNthPeriod was called with the expected offsets:
        // first iteration offset = 3, second iteration offset = 2
        verify(rcMock).getEndOfNextNthPeriod(eq(now), eq(3));
        verify(rcMock).getEndOfNextNthPeriod(eq(now), eq(2));

        // Verify that cleanPeriod was invoked with the Instants produced above
        verify(spyRemover).cleanPeriod(Instant.ofEpochMilli(3_000L));
        verify(spyRemover).cleanPeriod(Instant.ofEpochMilli(2_000L));

        // No more interactions with the mocks/spies
        verifyNoMoreInteractions(rcMock, spyRemover);
    }
}
