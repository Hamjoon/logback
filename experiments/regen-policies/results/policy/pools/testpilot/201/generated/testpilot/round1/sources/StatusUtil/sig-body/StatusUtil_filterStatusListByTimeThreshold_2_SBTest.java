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
public class StatusUtil_filterStatusListByTimeThreshold_2_SBTest {

    @Test
    public void testFilterStatusListByTimeThreshold() {
        // Prepare mock Status objects with deterministic timestamps
        Status s1 = Mockito.mock(Status.class);
        Status s2 = Mockito.mock(Status.class);
        Status s3 = Mockito.mock(Status.class);
        Mockito.when(s1.getTimestamp()).thenReturn(1_000L);
        Mockito.when(s2.getTimestamp()).thenReturn(2_000L);
        Mockito.when(s3.getTimestamp()).thenReturn(3_000L);

        // Build the raw list in a known order
        List<Status> rawList = new ArrayList<>();
        rawList.add(s1);
        rawList.add(s2);
        rawList.add(s3);

        // 1) Threshold that excludes the first element
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, 2_000L);
        assertThat("Only statuses with timestamp >= 2000 should be kept",
                filtered, Matchers.contains(s2, s3));

        // 2) Threshold lower than any timestamp → whole list should be returned unchanged
        List<Status> filteredAll = StatusUtil.filterStatusListByTimeThreshold(rawList, 0L);
        assertThat("All statuses should be kept when threshold is 0",
                filteredAll, Matchers.contains(s1, s2, s3));

        // 3) Threshold higher than any timestamp → empty list expected
        List<Status> filteredNone = StatusUtil.filterStatusListByTimeThreshold(rawList, 4_000L);
        assertTrue("No statuses should be kept when threshold exceeds all timestamps",
                filteredNone.isEmpty());
    }
}
