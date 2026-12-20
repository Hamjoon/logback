package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_containsMatch_14_SBTest {

    @Test
    public void testContainsMatch() {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create two mock Status objects with distinct messages
        Status statusError = Mockito.mock(Status.class);
        Mockito.when(statusError.getMessage()).thenReturn("Error occurred while processing");

        Status statusWarning = Mockito.mock(Status.class);
        Mockito.when(statusWarning.getMessage()).thenReturn("Warning: low memory");

        // The StatusManager should return a copy of the status list containing the two mocks
        List<Status> statusList = new ArrayList<>();
        statusList.add(statusError);
        statusList.add(statusWarning);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Instantiate the utility class under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // ----- Act & Assert ---------------------------------------------------
        // 1. Regex that matches the beginning of the first status message
        assertTrue("Should find a match for 'Error.*'", statusUtil.containsMatch("Error.*"));

        // 2. Regex that matches the beginning of the second status message
        assertTrue("Should find a match for 'Warning.*'", statusUtil.containsMatch("Warning.*"));

        // 3. Regex that does NOT match any status message
        assertFalse("Should not find a match for 'Info.*'", statusUtil.containsMatch("Info.*"));
    }
}
