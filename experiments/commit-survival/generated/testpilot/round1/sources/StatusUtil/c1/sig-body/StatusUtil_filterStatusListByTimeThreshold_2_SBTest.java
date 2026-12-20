package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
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
        // Arrange – create three mock Status objects with deterministic timestamps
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

        // Act – filter with a threshold that should keep the last two entries
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, 2000L);

        // Assert – only s2 and s3 are present, in the original order
        assertThat(filtered, Matchers.hasSize(2));
        assertThat(filtered, Matchers.contains(s2, s3));

        // Act – filter with a threshold higher than any timestamp
        List<Status> emptyFiltered = StatusUtil.filterStatusListByTimeThreshold(rawList, 4000L);

        // Assert – result should be empty
        assertTrue(emptyFiltered.isEmpty());

        // Verify that the original list has not been modified
        assertThat(rawList, Matchers.contains(s1, s2, s3));
    }
}
