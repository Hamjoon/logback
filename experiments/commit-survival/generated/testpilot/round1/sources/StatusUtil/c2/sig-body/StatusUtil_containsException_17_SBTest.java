package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;
import org.mockito.Mockito;

public class StatusUtil_containsException_17_SBTest {

    @Test
    public void testContainsException() {
        // Arrange – mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a list of Status objects containing an IllegalArgumentException
        List<Status> statusList = new ArrayList<>();
        IllegalArgumentException iae = new IllegalArgumentException("test exception");
        statusList.add(new ErrorStatus("error with IAE", this, iae));

        // Make the mocked StatusManager return the prepared list
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Create the StatusUtil instance under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Act & Assert – the list contains the IllegalArgumentException
        assertTrue("Should detect IllegalArgumentException", statusUtil.containsException(IllegalArgumentException.class));

        // Act & Assert – a different exception type is not present
        assertFalse("Should not detect NullPointerException", statusUtil.containsException(NullPointerException.class));
    }
}
