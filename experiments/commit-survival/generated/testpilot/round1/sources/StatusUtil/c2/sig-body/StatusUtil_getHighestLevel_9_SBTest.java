package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link StatusUtil#getHighestLevel(long)}.
 */
public class StatusUtil_getHighestLevel_9_SBTest {

    @Test
    public void testGetHighestLevel() {
        // -----------------------------------------------------------------
        // 1) Prepare a mock Context and a mock StatusManager that returns a
        //    list containing statuses of different levels.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockSm = Mockito.mock(StatusManager.class);

        List<Status> mixedStatuses = new ArrayList<>();
        mixedStatuses.add(new Status(Status.INFO, "info"));
        mixedStatuses.add(new Status(Status.WARN, "warn"));
        mixedStatuses.add(new Status(Status.ERROR, "error"));
        // The timestamps of the created Status objects are the current time,
        // which is > 0, therefore a threshold of 0 will include all of them.
        Mockito.when(mockSm.getCopyOfStatusList()).thenReturn(mixedStatuses);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockSm);

        StatusUtil util = new StatusUtil(mockContext);

        // The highest level among INFO, WARN and ERROR is ERROR.
        int highest = util.getHighestLevel(0L);
        assertEquals("The highest level should be ERROR", Status.ERROR, highest);

        // -----------------------------------------------------------------
        // 2) Verify the default behaviour when the status list is empty.
        // -----------------------------------------------------------------
        List<Status> emptyList = new ArrayList<>();
        Mockito.when(mockSm.getCopyOfStatusList()).thenReturn(emptyList);

        int highestWhenEmpty = util.getHighestLevel(0L);
        // According to the implementation the default is Status.INFO.
        assertEquals("When no statuses are present the default level should be INFO",
                Status.INFO, highestWhenEmpty);
    }
}
