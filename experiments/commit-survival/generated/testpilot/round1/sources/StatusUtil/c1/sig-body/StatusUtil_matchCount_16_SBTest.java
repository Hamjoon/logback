package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Arrays;
import java.util.List;

public class StatusUtil_matchCount_16_SBTest {

    @Test
    public void testMatchCount() {
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create mock Status objects with distinct messages
        Status status1 = Mockito.mock(Status.class);
        Mockito.when(status1.getMessage()).thenReturn("Error occurred");
        Status status2 = Mockito.mock(Status.class);
        Mockito.when(status2.getMessage()).thenReturn("Warning: something");
        Status status3 = Mockito.mock(Status.class);
        Mockito.when(status3.getMessage()).thenReturn("Info: all good");

        // Prepare the list returned by the StatusManager
        List<Status> statusList = Arrays.asList(status1, status2, status3);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Instantiate the class under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Verify matchCount for different regexes
        int errorCount = statusUtil.matchCount("^Error");
        int warningCount = statusUtil.matchCount("^Warning");
        int allCount = statusUtil.matchCount(".*");

        assertEquals("Should match exactly one error message", 1, errorCount);
        assertEquals("Should match exactly one warning message", 1, warningCount);
        assertEquals("Should match all three messages", 3, allCount);
    }
}
