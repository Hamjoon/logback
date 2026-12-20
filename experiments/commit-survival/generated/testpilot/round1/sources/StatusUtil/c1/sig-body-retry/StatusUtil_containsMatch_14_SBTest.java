package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_containsMatch_14_SBTest {

    @Test
    public void testContainsMatch() {
        // Arrange: create a list of Status objects that the mocked StatusManager will return
        List<Status> statusList = new ArrayList<>();
        statusList.add(new InfoStatus("hello world", this));
        statusList.add(new InfoStatus("goodbye", this));

        // Mock a StatusManager to return the prepared list
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Mock a Context to return the mocked StatusManager
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the StatusUtil under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Act & Assert: a regex that matches an existing message should return true
        assertTrue("Regex 'hello' should match a status message", statusUtil.containsMatch("hello"));

        // Act & Assert: a regex that does not match any message should return false
        assertFalse("Regex 'foo' should not match any status message", statusUtil.containsMatch("foo"));
    }
}
