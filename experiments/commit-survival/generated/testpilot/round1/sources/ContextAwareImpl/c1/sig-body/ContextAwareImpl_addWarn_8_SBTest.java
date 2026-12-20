package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addWarn_8_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Origin object that will be used by ContextAwareImpl
        Object origin = new Object();

        // Create the ContextAwareImpl under test
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, origin);

        // Act: invoke addWarn with a test message
        String testMessage = "test warning message";
        contextAware.addWarn(testMessage);

        // Assert: a WarnStatus was added to the StatusManager with correct details
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        assertEquals("Message should match the one passed to addWarn", testMessage, capturedStatus.getMessage());
        assertEquals("Origin should be the object supplied to ContextAwareImpl", origin, capturedStatus.getOrigin());
    }
}
