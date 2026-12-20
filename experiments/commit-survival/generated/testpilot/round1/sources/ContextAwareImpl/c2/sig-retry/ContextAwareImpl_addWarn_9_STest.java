package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addWarn_9_STest {

    @Test
    public void testAddWarn() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Origin object required by ContextAwareImpl's constructor
        Object origin = new Object();

        // Create the ContextAwareImpl with the mocked Context and the origin
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);

        // (Optional) set the context again – harmless and mirrors typical usage
        impl.setContext(mockContext);

        String warningMessage = "Test warning message";
        RuntimeException exception = new RuntimeException("boom");

        // Act: invoke the method under test
        impl.addWarn(warningMessage, exception);

        // Assert: verify that a WarnStatus with the correct data was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        assertEquals("Message should match", warningMessage, capturedStatus.getMessage());
        assertEquals("Throwable should be the one supplied", exception, capturedStatus.getThrowable());
        assertSame("Origin should be the object supplied to the constructor", origin, capturedStatus.getOrigin());
    }
}
