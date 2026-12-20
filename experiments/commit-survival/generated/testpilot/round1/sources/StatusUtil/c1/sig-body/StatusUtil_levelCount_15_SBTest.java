package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link StatusUtil#levelCount(int, long)}.
 */
public class StatusUtil_levelCount_15_SBTest {

    @Test
    public void testLevelCount() {
        // ----- arrange -------------------------------------------------------
        // mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // create three mock Status objects with different levels and timestamps
        Status statusA = Mockito.mock(Status.class);
        Status statusB = Mockito.mock(Status.class);
        Status statusC = Mockito.mock(Status.class);

        // statusA : level = 2, timestamp = 1000
        Mockito.when(statusA.getLevel()).thenReturn(2);
        Mockito.when(statusA.getTimestamp()).thenReturn(1000L);

        // statusB : level = 2, timestamp = 2000
        Mockito.when(statusB.getLevel()).thenReturn(2);
        Mockito.when(statusB.getTimestamp()).thenReturn(2000L);

        // statusC : level = 1, timestamp = 5000
        Mockito.when(statusC.getLevel()).thenReturn(1);
        Mockito.when(statusC.getTimestamp()).thenReturn(5000L);

        // The StatusManager should return the list containing the three statuses
        List<Status> allStatuses = Arrays.asList(statusA, statusB, statusC);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(allStatuses);

        // instantiate the class under test
        StatusUtil util = new StatusUtil(mockContext);

        // ----- act -----------------------------------------------------------
        // Use a threshold that excludes statusA (timestamp 1000) but includes B and C
        long threshold = 1500L;
        int levelToCount = 2; // we want to count only level 2 statuses
        int count = util.levelCount(levelToCount, threshold);

        // ----- assert --------------------------------------------------------
        // Only statusB matches level 2 and is after the threshold, so count should be 1
        assertThat(count, is(1));
    }
}
