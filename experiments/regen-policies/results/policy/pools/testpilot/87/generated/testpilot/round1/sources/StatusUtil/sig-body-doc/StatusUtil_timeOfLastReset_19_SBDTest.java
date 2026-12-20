package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link StatusUtil#timeOfLastReset()}.
 */
public class StatusUtil_timeOfLastReset_19_SBDTest {

    @Test
    public void testTimeOfLastReset() {
        // ----- set up mocks -------------------------------------------------
        // Mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create three mock Status objects
        Status statusBeforeReset = Mockito.mock(Status.class);
        Status resetStatus = Mockito.mock(Status.class);
        Status statusAfterReset = Mockito.mock(Status.class);

        // Configure timestamps
        Mockito.when(statusBeforeReset.getTimestamp()).thenReturn(1_000L);
        Mockito.when(resetStatus.getTimestamp()).thenReturn(2_000L);
        Mockito.when(statusAfterReset.getTimestamp()).thenReturn(3_000L);

        // Configure messages
        Mockito.when(statusBeforeReset.getMessage()).thenReturn("some other message");
        Mockito.when(resetStatus.getMessage()).thenReturn(CoreConstants.RESET_MSG_PREFIX);
        Mockito.when(statusAfterReset.getMessage()).thenReturn("yet another message");

        // Build the status list: before‑reset, reset, after‑reset
        List<Status> statusList = new ArrayList<>();
        statusList.add(statusBeforeReset);
        statusList.add(resetStatus);
        statusList.add(statusAfterReset);

        // The StatusManager should return a copy of this list
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // ----- exercise the method under test --------------------------------
        StatusUtil util = new StatusUtil(mockContext);
        long resetTime = util.timeOfLastReset();

        // ----- verify the result ---------------------------------------------
        assertEquals("The timestamp of the last reset status should be returned",
                     2_000L, resetTime);

        // ----- now test the case where no reset status is present -----------
        // Remove the reset status from the list
        List<Status> noResetList = new ArrayList<>();
        noResetList.add(statusBeforeReset);
        noResetList.add(statusAfterReset);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(noResetList);

        long noResetTime = util.timeOfLastReset();
        assertEquals("When no reset status exists the method should return -1",
                     -1L, noResetTime);
    }
}
