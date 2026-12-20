package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link StatusUtil#getHighestLevel(long)}.
 */
public class StatusUtil_getHighestLevel_9_SBTest {

    @Test
    public void testGetHighestLevel() {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        ch.qos.logback.core.status.StatusManager mockSm = Mockito.mock(ch.qos.logback.core.status.StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockSm);

        // Create mock Status objects with distinct timestamps and levels
        Status infoStatus = Mockito.mock(Status.class);
        Mockito.when(infoStatus.getLevel()).thenReturn(Status.INFO);
        Mockito.when(infoStatus.getTimestamp()).thenReturn(500L);   // older than threshold

        Status warnStatus = Mockito.mock(Status.class);
        Mockito.when(warnStatus.getLevel()).thenReturn(Status.WARN);
        Mockito.when(warnStatus.getTimestamp()).thenReturn(1500L); // within threshold

        Status errorStatus = Mockito.mock(Status.class);
        Mockito.when(errorStatus.getLevel()).thenReturn(Status.ERROR);
        Mockito.when(errorStatus.getTimestamp()).thenReturn(2000L); // within threshold

        // Assemble the full status list returned by the mocked StatusManager
        List<Status> allStatuses = new ArrayList<>();
        allStatuses.add(infoStatus);
        allStatuses.add(warnStatus);
        allStatuses.add(errorStatus);
        Mockito.when(mockSm.getCopyOfStatusList()).thenReturn(allStatuses);

        // Initialise the StatusUtil with the mocked context
        StatusUtil util = new StatusUtil();
        util.setContext(mockContext);

        // ----- Act & Assert ---------------------------------------------------
        // 1. Threshold that excludes the INFO status; highest should be ERROR
        int highestLevel = util.getHighestLevel(1000L);
        assertEquals("Expected highest level to be ERROR (2) when threshold is 1000", Status.ERROR, highestLevel);

        // 2. Threshold that excludes all statuses; should fall back to INFO
        int highestLevelWhenNone = util.getHighestLevel(2500L);
        assertEquals("Expected highest level to default to INFO (0) when no statuses match", Status.INFO, highestLevelWhenNone);
    }
}
