package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link StatusUtil#filterStatusListByTimeThreshold(List, long)}.
 */
public class StatusUtil_filterStatusListByTimeThreshold_2_SBTest {

    @Test
    public void testFilterStatusListByTimeThreshold() {
        // Arrange: create three mock Status objects with deterministic timestamps
        Status s1 = Mockito.mock(Status.class);
        Status s2 = Mockito.mock(Status.class);
        Status s3 = Mockito.mock(Status.class);

        Mockito.when(s1.getTimestamp()).thenReturn(1000L);
        Mockito.when(s2.getTimestamp()).thenReturn(2000L);
        Mockito.when(s3.getTimestamp()).thenReturn(3000L);

        List<Status> rawList = new ArrayList<>();
        rawList.add(s1);
        rawList.add(s2);
        rawList.add(s3);

        long threshold = 2000L; // include timestamps >= 2000

        // Act: filter the list
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);

        // Assert: only s2 and s3 should be present, order preserved
        assertThat("Filtered list should contain exactly two elements", filtered, hasSize(2));
        assertThat("First element should be the status with timestamp 2000", filtered.get(0), is(s2));
        assertThat("Second element should be the status with timestamp 3000", filtered.get(1), is(s3));

        // Also verify that the original list is unchanged
        assertThat("Original list should still contain three elements", rawList, hasSize(3));
        assertThat("Original list order should be unchanged", rawList, contains(s1, s2, s3));
    }
}
