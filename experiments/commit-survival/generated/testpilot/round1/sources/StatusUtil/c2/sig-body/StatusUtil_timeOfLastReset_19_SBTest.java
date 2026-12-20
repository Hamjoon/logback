package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link StatusUtil#timeOfLastReset()}.
 */
public class StatusUtil_timeOfLastReset_19_SBTest {

    @Test
    public void testTimeOfLastReset() {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a Status that represents a reset message
        Status resetStatus = Mockito.mock(Status.class);
        long expectedTimestamp = 123456789L;
        Mockito.when(resetStatus.getMessage()).thenReturn(CoreConstants.RESET_MSG_PREFIX);
        Mockito.when(resetStatus.getTimestamp()).thenReturn(expectedTimestamp);

        // Create another Status with a different message
        Status otherStatus = Mockito.mock(Status.class);
        Mockito.when(otherStatus.getMessage()).thenReturn("some other message");
        Mockito.when(otherStatus.getTimestamp()).thenReturn(42L);

        // List containing both statuses – the reset status is the last one
        List<Status> statusListWithReset = new ArrayList<>();
        statusListWithReset.add(otherStatus);
        statusListWithReset.add(resetStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusListWithReset);

        // Instantiate the class under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // ----- Act -----------------------------------------------------------
        long actualTimestamp = statusUtil.timeOfLastReset();

        // ----- Assert --------------------------------------------------------
        assertEquals("The timestamp of the last reset status should be returned",
                expectedTimestamp, actualTimestamp);

        // ----- Now test the case where there is no reset message ------------
        List<Status> statusListWithoutReset = new ArrayList<>();
        statusListWithoutReset.add(otherStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusListWithoutReset);

        long noResetResult = statusUtil.timeOfLastReset();

        assertEquals("When no reset message is present, -1 should be returned",
                -1L, noResetResult);
    }
}
