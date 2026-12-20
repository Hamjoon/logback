package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link StatusUtil#timeOfLastReset()}.
 */
public class StatusUtil_timeOfLastReset_19_SBDTest {

    @Test
    public void testTimeOfLastReset() {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a StatusUtil instance that uses the mocked Context
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // ---- Scenario 1: a reset message is present (latest reset should be returned)
        Status status1 = Mockito.mock(Status.class);
        Mockito.when(status1.getMessage()).thenReturn("some other message");
        Mockito.when(status1.getTimestamp()).thenReturn(1000L);

        Status status2 = Mockito.mock(Status.class);
        Mockito.when(status2.getMessage()).thenReturn(CoreConstants.RESET_MSG_PREFIX);
        Mockito.when(status2.getTimestamp()).thenReturn(2000L);

        Status status3 = Mockito.mock(Status.class);
        Mockito.when(status3.getMessage()).thenReturn(CoreConstants.RESET_MSG_PREFIX);
        Mockito.when(status3.getTimestamp()).thenReturn(3000L); // latest reset

        List<Status> listWithReset = new ArrayList<>();
        listWithReset.add(status1);
        listWithReset.add(status2);
        listWithReset.add(status3);

        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(listWithReset);

        // Act & Assert
        long latestReset = statusUtil.timeOfLastReset();
        assertEquals("The timestamp of the latest reset status should be returned", 3000L, latestReset);

        // ---- Scenario 2: no reset message in the list (should return -1)
        Status other1 = Mockito.mock(Status.class);
        Mockito.when(other1.getMessage()).thenReturn("info");
        Mockito.when(other1.getTimestamp()).thenReturn(4000L);

        Status other2 = Mockito.mock(Status.class);
        Mockito.when(other2.getMessage()).thenReturn("warning");
        Mockito.when(other2.getTimestamp()).thenReturn(5000L);

        List<Status> listWithoutReset = new ArrayList<>();
        listWithoutReset.add(other1);
        listWithoutReset.add(other2);

        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(listWithoutReset);

        long noReset = statusUtil.timeOfLastReset();
        assertEquals("When no reset status is present, -1 should be returned", -1L, noReset);
    }
}
