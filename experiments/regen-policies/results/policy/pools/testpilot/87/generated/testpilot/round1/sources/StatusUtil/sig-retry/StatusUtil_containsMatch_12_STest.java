package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_containsMatch_12_STest {

    @Test
    public void testContainsMatch() {
        // Arrange – create a mock Context and a mock StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a Status instance that matches the regex and level we will query
        Status matchingStatus = new BasicStatus(Status.ERROR, mockContext, "Test error message", null);
        // Create another Status that does NOT match (different level and message)
        Status nonMatchingStatus = new BasicStatus(Status.INFO, mockContext, "Just info", null);

        // Stub the StatusManager to return a list containing both statuses
        List<Status> statusList = List.of(matchingStatus, nonMatchingStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Act & Assert – positive case: a status with level >= ERROR and message matching regex exists
        boolean contains = StatusUtil.containsMatch(mockContext, 0L, Status.ERROR, "Test.*");
        assertTrue("Expected containsMatch to return true for a matching status", contains);

        // Act & Assert – negative case: ask for a level higher than any status (e.g., WARN) with a regex that does not match
        boolean notContains = StatusUtil.containsMatch(mockContext, 0L, Status.WARN, "NoMatch.*");
        assertFalse("Expected containsMatch to return false when no status matches", notContains);
    }
}
