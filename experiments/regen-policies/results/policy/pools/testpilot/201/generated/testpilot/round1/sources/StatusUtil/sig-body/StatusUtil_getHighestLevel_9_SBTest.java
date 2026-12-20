package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class StatusUtil_getHighestLevel_9_SBTest {

    @Test
    public void testGetHighestLevel() {
        // Mock the Context and its StatusManager
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // Create three mock Status objects with different timestamps and levels
        Status s1 = Mockito.mock(Status.class);
        Status s2 = Mockito.mock(Status.class);
        Status s3 = Mockito.mock(Status.class);

        // s1: before the threshold, low level
        Mockito.when(s1.getTimestamp()).thenReturn(1000L);
        Mockito.when(s1.getLevel()).thenReturn(10);

        // s2: after the threshold, medium level
        Mockito.when(s2.getTimestamp()).thenReturn(2000L);
        Mockito.when(s2.getLevel()).thenReturn(20);

        // s3: after the threshold, highest level
        Mockito.when(s3.getTimestamp()).thenReturn(3000L);
        Mockito.when(s3.getLevel()).thenReturn(30);

        // The StatusManager returns the full list of statuses
        List<Status> allStatuses = Arrays.asList(s1, s2, s3);
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(allStatuses);

        // Instantiate the utility under test
        StatusUtil util = new StatusUtil(context);

        // -------------------------------------------------
        // Case 1: threshold filters out s1, expects max level = 30 (from s3)
        // -------------------------------------------------
        int highestLevel = util.getHighestLevel(1500L);
        assertEquals(30, highestLevel);

        // -------------------------------------------------
        // Case 2: threshold higher than any timestamp, expects default INFO level
        // -------------------------------------------------
        int highestLevelWhenNone = util.getHighestLevel(4000L);
        assertEquals(Status.INFO, highestLevelWhenNone);
    }
}
