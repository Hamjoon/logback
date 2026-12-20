package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayList;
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

        // Build a list of Status objects with known levels
        List<Status> statusList = new ArrayList<>();
        statusList.add(new ErrorStatus("error 1", null));
        statusList.add(new ErrorStatus("error 2", null));
        statusList.add(new WarnStatus("warn 1", null));
        statusList.add(new InfoStatus("info 1", null));

        // The StatusUtil implementation calls getCopyOfStatusList()
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Create the utility under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Act: count ERROR level statuses with a threshold that includes all entries (0L)
        int errorCount = statusUtil.levelCount(Status.ERROR, 0L);

        // Assert: we expect exactly the two ErrorStatus instances
        assertEquals("There should be exactly 2 ERROR level statuses", 2, errorCount);
    }
}
