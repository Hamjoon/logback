package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_containsException_17_STest {

    @Test
    public void testContainsException() {
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Prepare a list of Status objects, one containing an IllegalArgumentException
        List<Status> statusList = new ArrayList<>();
        statusList.add(new ErrorStatus("error with IAE", this, new IllegalArgumentException("bad argument")));
        statusList.add(new InfoStatus("just info", this));

        // Make the mocked StatusManager return the prepared list
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Create the StatusUtil instance under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Verify that the method correctly detects the presence of IllegalArgumentException
        assertTrue("Should contain IllegalArgumentException", statusUtil.containsException(IllegalArgumentException.class));

        // Verify that a different exception type is not reported as present
        assertFalse("Should not contain NullPointerException", statusUtil.containsException(NullPointerException.class));
    }
}
