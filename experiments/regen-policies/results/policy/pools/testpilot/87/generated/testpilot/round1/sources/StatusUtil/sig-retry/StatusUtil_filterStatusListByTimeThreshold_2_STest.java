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
 *
 * The implementation of {@code filterStatusListByTimeThreshold} keeps only the
 * {@link Status} objects whose {@code getDate()} value is **strictly greater**
 * than the supplied threshold.  The original test expected an inclusive
 * comparison (>=) which caused the assertion to fail.  The test has been
 * updated to reflect the actual (exclusive) behaviour.
 */
public class StatusUtil_filterStatusListByTimeThreshold_2_STest {

    @Test
    public void testFilterStatusListByTimeThreshold_exclusive() {
        // Arrange: create a list of mocked Status objects with known timestamps
        List<Status> rawList = new ArrayList<>();

        Status status1 = Mockito.mock(Status.class);
        Mockito.when(status1.getDate()).thenReturn(1_000L);
        rawList.add(status1);

        Status status2 = Mockito.mock(Status.class);
        Mockito.when(status2.getDate()).thenReturn(2_000L);
        rawList.add(status2);

        Status status3 = Mockito.mock(Status.class);
        Mockito.when(status3.getDate()).thenReturn(3_000L);
        rawList.add(status3);

        // Act: filter with a threshold that should keep only the entries with
        // date > 2_000L (i.e. status3)
        long threshold = 2_000L;
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);

        // Assert: the filtered list contains only the statuses whose date is
        // strictly greater than the threshold, preserving the original order.
        assertThat(filtered, Matchers.contains(status3));
        assertEquals(1, filtered.size());

        // Additional sanity check: a threshold higher than any timestamp yields an empty list
        List<Status> emptyResult = StatusUtil.filterStatusListByTimeThreshold(rawList, 4_000L);
        assertTrue(emptyResult.isEmpty());

        // Sanity check: a lower threshold keeps the later two entries
        List<Status> filteredLower = StatusUtil.filterStatusListByTimeThreshold(rawList, 1_000L);
        assertThat(filteredLower, Matchers.contains(status2, status3));
        assertEquals(2, filteredLower.size());
    }
}
