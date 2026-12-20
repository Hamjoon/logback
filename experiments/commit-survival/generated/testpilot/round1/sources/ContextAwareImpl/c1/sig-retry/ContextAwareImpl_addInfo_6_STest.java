package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addInfo_6_STest {

    @Test
    public void testAddInfo() {
        // Arrange: mock collaborators
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // The origin object that ContextAwareImpl will store
        Object origin = new Object();

        // ContextAwareImpl does not have a no‑arg constructor; use the (Context, Object) one
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, origin);

        String testMessage = "Test info message";

        // Act: invoke the method under test
        contextAware.addInfo(testMessage);

        // Assert: verify that an InfoStatus with the correct message and origin was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match the one passed to addInfo", testMessage, capturedStatus.getMessage());
        assertSame("Origin should be the object supplied to the constructor", origin, capturedStatus.getOrigin());
    }
}
