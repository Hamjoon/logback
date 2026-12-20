package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;
import java.util.Arrays;

/**
 * Tests for {@link StatusUtil#isWarningOrErrorFree(long)}.
 */
public class StatusUtil_isWarningOrErrorFree_11_STest {

    @Test
    public void testIsWarningOrErrorFree() {
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a harmless INFO status (timestamp 100)
        Status infoStatus = Mockito.mock(Status.class);
        Mockito.when(infoStatus.getLevel()).thenReturn(Status.INFO);
        Mockito.when(infoStatus.getTimestamp()).thenReturn(100L);

        // Create a WARN status (timestamp 200)
        Status warnStatus = Mockito.mock(Status.class);
        Mockito.when(warnStatus.getLevel()).thenReturn(Status.WARN);
        Mockito.when(warnStatus.getTimestamp()).thenReturn(200L);

        // The status list contains both statuses
        List<Status> statusList = Arrays.asList(infoStatus, warnStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Instantiate the utility with the mocked context
        StatusUtil util = new StatusUtil(mockContext);

        // Threshold before the WARN status → should detect a warning/error → false
        assertFalse("Expected warning/error to be detected before timestamp 150", 
                    util.isWarningOrErrorFree(150L));

        // Threshold after the WARN status → no warning/error after threshold → true
        assertTrue("Expected no warning/error after timestamp 250", 
                   util.isWarningOrErrorFree(250L));
    }
}
