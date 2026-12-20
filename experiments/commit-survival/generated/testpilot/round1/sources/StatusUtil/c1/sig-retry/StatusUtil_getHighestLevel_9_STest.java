package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_getHighestLevel_9_STest {

    @Test
    public void testGetHighestLevel() {
        // ----- arrange -------------------------------------------------------
        // mock three Status objects with different levels and timestamps
        Status infoStatus = Mockito.mock(Status.class);
        Mockito.when(infoStatus.getLevel()).thenReturn(Status.INFO);
        Mockito.when(infoStatus.getDate()).thenReturn(1_000L);

        Status warnStatus = Mockito.mock(Status.class);
        Mockito.when(warnStatus.getLevel()).thenReturn(Status.WARN);
        Mockito.when(warnStatus.getDate()).thenReturn(2_000L);

        Status errorStatus = Mockito.mock(Status.class);
        Mockito.when(errorStatus.getLevel()).thenReturn(Status.ERROR);
        Mockito.when(errorStatus.getDate()).thenReturn(3_000L);

        // assemble the list that the StatusManager will return
        List<Status> statusList = Arrays.asList(infoStatus, warnStatus, errorStatus);

        // mock the StatusManager to return the prepared list
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(statusList);

        // mock the Context to return the mocked StatusManager
        Context context = Mockito.mock(Context.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // create the util instance under test
        StatusUtil util = new StatusUtil(context);

        // ----- act & assert ---------------------------------------------------
        // threshold that excludes the INFO status but includes WARN and ERROR
        int highest = util.getHighestLevel(1_500L);
        assertEquals("Highest level after threshold 1500 should be ERROR",
                Status.ERROR, highest);

        // threshold that excludes all statuses – expect UNDEFINED_INT
        int undefined = util.getHighestLevel(4_000L);
        // CoreConstants.UNDEFINED_INT is not available in this version; use Integer.MIN_VALUE
        assertEquals("No status after threshold 4000 should yield UNDEFINED_INT",
                Integer.MIN_VALUE, undefined);
    }
}
