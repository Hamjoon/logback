package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_timeOfLastReset_19_SBDTest {

    @Test
    public void testTimeOfLastReset() {
        // ------------------------------------------------------------
        // Arrange – mock the Logback infrastructure (Context & StatusManager)
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ------------------------------------------------------------
        // Create a list that contains a normal status and a reset status
        // ------------------------------------------------------------
        Status normalStatus = Mockito.mock(Status.class);
        Mockito.when(normalStatus.getMessage()).thenReturn("some other message");
        Mockito.when(normalStatus.getTimestamp()).thenReturn(111L);

        Status resetStatus = Mockito.mock(Status.class);
        Mockito.when(resetStatus.getMessage()).thenReturn(CoreConstants.RESET_MSG_PREFIX);
        long expectedTimestamp = 123_456_789L;
        Mockito.when(resetStatus.getTimestamp()).thenReturn(expectedTimestamp);

        List<Status> mixedList = new ArrayList<>();
        mixedList.add(normalStatus); // earlier entry
        mixedList.add(resetStatus);  // last entry – should be found

        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(mixedList);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        StatusUtil util = new StatusUtil();
        util.setContext(mockContext);
        long actualTimestamp = util.timeOfLastReset();

        // ------------------------------------------------------------
        // Assert – the timestamp of the reset status is returned
        // ------------------------------------------------------------
        assertEquals("The method should return the timestamp of the last reset status",
                expectedTimestamp, actualTimestamp);

        // ------------------------------------------------------------
        // Now verify the behaviour when no reset message is present
        // ------------------------------------------------------------
        List<Status> noResetList = new ArrayList<>();
        noResetList.add(normalStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(noResetList);

        long noResetResult = util.timeOfLastReset();
        assertEquals("When no reset status is present the method should return -1",
                -1L, noResetResult);
    }
}
