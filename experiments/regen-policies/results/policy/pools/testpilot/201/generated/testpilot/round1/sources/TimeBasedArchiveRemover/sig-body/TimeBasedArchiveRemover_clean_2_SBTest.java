package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import java.time.Instant;
import java.util.List;
import org.mockito.ArgumentCaptor;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class TimeBasedArchiveRemover_clean_2_SBTest {

    @Test
    public void testClean() {
        // ---- Arrange ---------------------------------------------------------
        // The instant that will be passed to clean(...)
        Instant now = Instant.ofEpochMilli(1_600_000_000_000L); // arbitrary fixed point

        // Create a spy of the remover so we can stub/verify protected methods
        TimeBasedArchiveRemover remover = spy(new TimeBasedArchiveRemover());

        // Mock the RollingCalendar used inside the remover
        RollingCalendar rcMock = mock(RollingCalendar.class);
        // the field `rc` in TimeBasedArchiveRemover is package‑private, we can set it directly
        remover.rc = rcMock;

        // Stub the helper methods that drive the loop
        // Simulate that 3 periods have elapsed since the last clean
        doReturn(3).when(remover).computeElapsedPeriodsSinceLastClean(anyLong());
        // The offset that marks the “oldest” period we want to delete
        doReturn(5).when(remover).getPeriodOffsetForDeletionTarget();

        // For each offset we expect a call to rc.getEndOfNextNthPeriod(now, offset)
        // Return a deterministic Instant that encodes the offset (for easy verification)
        // offset -> now + offset * 1000 ms
        when(rcMock.getEndOfNextNthPeriod(eq(now), anyInt())).thenAnswer(invocation -> {
            int offset = invocation.getArgument(1);
            return Instant.ofEpochMilli(now.toEpochMilli() + offset * 1_000L);
        });

        // ---- Act -------------------------------------------------------------
        remover.clean(now);

        // ---- Assert ----------------------------------------------------------
        // Capture the Instants passed to cleanPeriod(...)
        ArgumentCaptor<Instant> captor = ArgumentCaptor.forClass(Instant.class);
        verify(remover, times(3)).cleanPeriod(captor.capture());

        List<Instant> capturedInstants = captor.getAllValues();

        // Expected offsets: getPeriodOffsetForDeletionTarget() - i  for i = 0..2
        // i = 0 -> offset 5, i = 1 -> offset 4, i = 2 -> offset 3
        Instant expected0 = Instant.ofEpochMilli(now.toEpochMilli() + 5 * 1_000L);
        Instant expected1 = Instant.ofEpochMilli(now.toEpochMilli() + 4 * 1_000L);
        Instant expected2 = Instant.ofEpochMilli(now.toEpochMilli() + 3 * 1_000L);

        assertThat(capturedInstants, contains(expected0, expected1, expected2));

        // Verify that the internal heartbeat was updated to the supplied instant
        // (lastHeartBeat is package‑private long)
        assertEquals(now.toEpochMilli(), remover.lastHeartBeat);
    }
}
