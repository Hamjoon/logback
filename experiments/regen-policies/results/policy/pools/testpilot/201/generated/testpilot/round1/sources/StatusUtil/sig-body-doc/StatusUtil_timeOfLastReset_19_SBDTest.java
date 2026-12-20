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
        // ----- Arrange -------------------------------------------------------
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Mock a Status that represents a reset event
        Status resetStatus = Mockito.mock(Status.class);
        Mockito.when(resetStatus.getMessage()).thenReturn(CoreConstants.RESET_MSG_PREFIX);
        long expectedResetTimestamp = 12345L;
        Mockito.when(resetStatus.getTimestamp()).thenReturn(expectedResetTimestamp);

        // Mock a normal (non‑reset) Status
        Status normalStatus = Mockito.mock(Status.class);
        Mockito.when(normalStatus.getMessage()).thenReturn("normal message");
        Mockito.when(normalStatus.getTimestamp()).thenReturn(67890L);

        // List containing a normal status followed by a reset status
        List<Status> listWithReset = new ArrayList<>();
        listWithReset.add(normalStatus);
        listWithReset.add(resetStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(listWithReset);

        // Create the StatusUtil under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // ----- Act -----------------------------------------------------------
        long actualResetTimestamp = statusUtil.timeOfLastReset();

        // ----- Assert --------------------------------------------------------
        assertEquals("Should return the timestamp of the last reset status",
                expectedResetTimestamp, actualResetTimestamp);

        // ----- Now test the case where no reset status is present ------------
        List<Status> listWithoutReset = new ArrayList<>();
        listWithoutReset.add(normalStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(listWithoutReset);

        long noResetResult = statusUtil.timeOfLastReset();

        assertEquals("When no reset status is present, method should return -1",
                -1L, noResetResult);
    }
}
