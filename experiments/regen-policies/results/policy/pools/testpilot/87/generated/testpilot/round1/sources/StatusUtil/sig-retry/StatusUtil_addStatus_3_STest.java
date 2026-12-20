package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.mockito.Mockito;

public class StatusUtil_addStatus_3_STest {

    @Test
    public void testAddStatus() {
        // -------------------------------------------------
        // Scenario 1: the status origin is a Context that has a StatusManager.
        // -------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // create a concrete Status whose origin is the mocked Context
        ErrorStatus statusWithContext = new ErrorStatus("test message 1", mockContext);

        // invoke the method under test (instance method)
        StatusUtil statusUtil = new StatusUtil();
        statusUtil.addStatus(statusWithContext);

        // verify that the StatusManager was retrieved from the Context and that the status was added
        Mockito.verify(mockContext, Mockito.times(1)).getStatusManager();
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusWithContext);

        // -------------------------------------------------
        // Scenario 2: the status origin is NOT a Context (no StatusManager should be touched).
        // -------------------------------------------------
        // reset the mocks to clear previous interactions
        Mockito.reset(mockContext, mockStatusManager);

        Object nonContextOrigin = new Object();
        ErrorStatus statusWithoutContext = new ErrorStatus("test message 2", nonContextOrigin);

        // invoke the method again with a status whose origin is not a Context
        statusUtil.addStatus(statusWithoutContext);

        // verify that no interaction with the Context or its StatusManager occurred
        Mockito.verifyNoInteractions(mockContext, mockStatusManager);
    }
}
