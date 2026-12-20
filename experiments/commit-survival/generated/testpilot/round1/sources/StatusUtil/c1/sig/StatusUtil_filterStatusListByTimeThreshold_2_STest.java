package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusUtil#filterStatusListByTimeThreshold(List, long)}.
 */
public class StatusUtil_filterStatusListByTimeThreshold_2_STest {

    @Test
    public void testFilterStatusListByTimeThreshold() {
        // Arrange: create three mock Status objects with distinct timestamps
        Status statusOld = Mockito.mock(Status.class);
        Status statusAtThreshold = Mockito.mock(Status.class);
        Status statusNew = Mockito.mock(Status.class);

        Mockito.when(statusOld.getTimestamp()).thenReturn(1_000L);
        Mockito.when(statusAtThreshold.getTimestamp()).thenReturn(2_000L);
        Mockito.when(statusNew.getTimestamp()).thenReturn(3_000L);

        List<Status> rawList = new ArrayList<>();
        rawList.add(statusOld);
        rawList.add(statusAtThreshold);
        rawList.add(statusNew);

        long threshold = 2_000L; // keep statuses with timestamp >= 2000

        // Act: filter the list
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);

        // Assert: only the two statuses with timestamps >= threshold are kept,
        // and the original order is preserved.
        assertEquals("Filtered list should contain exactly two elements", 2, filtered.size());
        assertSame("First element should be the status at the threshold", statusAtThreshold, filtered.get(0));
        assertSame("Second element should be the newest status", statusNew, filtered.get(1));
        // Ensure the old status is not present
        assertFalse("Old status must not be present in the filtered list", filtered.contains(statusOld));
    }
}
