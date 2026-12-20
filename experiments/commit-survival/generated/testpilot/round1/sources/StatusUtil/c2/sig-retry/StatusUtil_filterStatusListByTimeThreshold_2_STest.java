package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link StatusUtil#filterStatusListByTimeThreshold(List, long)}.
 */
public class StatusUtil_filterStatusListByTimeThreshold_2_STest {

    @Test
    public void testFilterStatusListByTimeThreshold() {
        // Arrange: create three mock Status objects with deterministic timestamps
        Status statusOld = Mockito.mock(Status.class);
        Mockito.when(statusOld.getDate()).thenReturn(500L);   // older than threshold

        Status statusAtThreshold = Mockito.mock(Status.class);
        Mockito.when(statusAtThreshold.getDate()).thenReturn(1000L); // exactly at threshold

        Status statusNew = Mockito.mock(Status.class);
        Mockito.when(statusNew.getDate()).thenReturn(1500L); // newer than threshold

        List<Status> rawList = new ArrayList<>();
        rawList.add(statusOld);
        rawList.add(statusAtThreshold);
        rawList.add(statusNew);

        long threshold = 1000L;

        // Act: filter the list
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);

        // Assert: only the statuses with date > threshold are kept (the implementation uses a strict > check)
        assertThat(filtered, Matchers.contains(statusNew));
        // Also verify that the size is as expected
        assertEquals(1, filtered.size());

        // Verify that getDate() was called on each mock (optional sanity check)
        Mockito.verify(statusOld).getDate();
        Mockito.verify(statusAtThreshold).getDate();
        Mockito.verify(statusNew).getDate();
    }
}
