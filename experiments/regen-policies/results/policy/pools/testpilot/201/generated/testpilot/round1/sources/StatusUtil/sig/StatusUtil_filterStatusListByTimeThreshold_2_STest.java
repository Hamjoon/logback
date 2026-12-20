package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link StatusUtil#filterStatusListByTimeThreshold(List, long)}.
 */
public class StatusUtil_filterStatusListByTimeThreshold_2_STest {

    @Test
    public void testFilterStatusListByTimeThreshold() {
        // Create three mock Status objects with deterministic timestamps.
        Status s1 = Mockito.mock(Status.class);
        Status s2 = Mockito.mock(Status.class);
        Status s3 = Mockito.mock(Status.class);

        // Stub getTimestamp() to return specific values.
        Mockito.when(s1.getTimestamp()).thenReturn(1_000L);
        Mockito.when(s2.getTimestamp()).thenReturn(2_000L);
        Mockito.when(s3.getTimestamp()).thenReturn(3_000L);

        // Assemble the raw list (order matters).
        List<Status> rawList = Arrays.asList(s1, s2, s3);

        // Apply the filter with a threshold that should keep only s3.
        long threshold = 2_500L;
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);

        // Verify the result contains exactly the expected element and preserves order.
        assertThat("Filtered list should contain a single element", filtered, Matchers.hasSize(1));
        assertThat("The element retained should be the one with timestamp > threshold", filtered,
                Matchers.contains(s3));

        // Ensure the original list is unchanged.
        assertThat("Original list should remain unchanged", rawList, Matchers.contains(s1, s2, s3));
    }
}
