package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link StatusUtil#levelCount(int, long)}.
 */
public class StatusUtil_levelCount_15_SBTest {

    @Test
    public void testLevelCount() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create three mock Status objects with different levels
        Status statusA = Mockito.mock(Status.class);
        Status statusB = Mockito.mock(Status.class);
        Status statusC = Mockito.mock(Status.class);

        // Define levels: two statuses with level 1, one with level 2
        Mockito.when(statusA.getLevel()).thenReturn(1);
        Mockito.when(statusB.getLevel()).thenReturn(2);
        Mockito.when(statusC.getLevel()).thenReturn(1);

        // Timestamps can be any value; use the current time for simplicity
        long now = System.currentTimeMillis();
        Mockito.when(statusA.getTimestamp()).thenReturn(now);
        Mockito.when(statusB.getTimestamp()).thenReturn(now);
        Mockito.when(statusC.getTimestamp()).thenReturn(now);

        // The StatusManager should return the list of mocked statuses
        List<Status> statusList = Arrays.asList(statusA, statusB, statusC);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Create the StatusUtil instance under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Act: count statuses with level 1 using a threshold that includes all entries
        // (0 means “no time filtering”, i.e., include every status)
        int count = statusUtil.levelCount(1, 0L);

        // Assert: exactly two statuses have level 1
        assertEquals("Expected two statuses with level 1", 2, count);
    }
}
