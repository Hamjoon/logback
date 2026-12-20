package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

public class StatusUtil_filterStatusListByTimeThreshold_2_SBTest {

    @Test
    public void testFilterStatusListByTimeThreshold() {
        // Arrange: create three mock Status objects with deterministic timestamps
        Status s1 = Mockito.mock(Status.class);
        Mockito.when(s1.getTimestamp()).thenReturn(1000L);
        Status s2 = Mockito.mock(Status.class);
        Mockito.when(s2.getTimestamp()).thenReturn(2000L);
        Status s3 = Mockito.mock(Status.class);
        Mockito.when(s3.getTimestamp()).thenReturn(3000L);

        List<Status> rawList = Arrays.asList(s1, s2, s3);
        long threshold = 2000L; // include timestamps >= 2000

        // Act: invoke the method under test
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);

        // Assert: only s2 and s3 should be present, preserving order
        assertThat(filtered, Matchers.contains(s2, s3));
        assertEquals(2, filtered.size());
    }
}
