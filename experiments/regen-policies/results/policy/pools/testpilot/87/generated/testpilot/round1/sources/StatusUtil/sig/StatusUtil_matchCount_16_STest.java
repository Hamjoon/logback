package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import static org.mockito.Mockito.*;

public class StatusUtil_matchCount_16_STest {

    @Test
    public void testMatchCount() {
        // Arrange: create a mock Context and a mock StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);

        // Create three mock Status objects with different messages
        Status status1 = mock(Status.class);
        when(status1.getMessage()).thenReturn("error occurred while processing");
        Status status2 = mock(Status.class);
        when(status2.getMessage()).thenReturn("warning: low memory");
        Status status3 = mock(Status.class);
        when(status3.getMessage()).thenReturn("error: null pointer exception");

        // Prepare the list that the StatusManager will return
        List<Status> statusList = Arrays.asList(status1, status2, status3);
        when(mockManager.getCopyOfStatusList()).thenReturn(statusList);

        // Act: create the StatusUtil and invoke matchCount with a regex that matches "error" messages
        StatusUtil util = new StatusUtil(mockContext);
        int count = util.matchCount("error.*");

        // Assert: only the two error messages should be counted
        assertEquals("Expected two status messages matching the regex", 2, count);
    }
}
