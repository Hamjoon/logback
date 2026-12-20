package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusUtil_addInfo_4_STest {

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockManager);

        // Arrange: mock a caller that implements ContextAware and returns the mock Context
        ContextAware caller = Mockito.mock(ContextAware.class);
        Mockito.when(caller.getContext()).thenReturn(mockContext);

        String testMessage = "sample info message";

        // Act: invoke the method under test using an instance of StatusUtil
        StatusUtil statusUtil = new StatusUtil();
        statusUtil.addInfo(caller, testMessage);

        // Assert: verify that an InfoStatus was added to the manager with correct data
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match the one supplied", testMessage, capturedStatus.getMessage());
        assertEquals("Origin (caller) should be the supplied object", caller, capturedStatus.getOrigin());
    }
}
