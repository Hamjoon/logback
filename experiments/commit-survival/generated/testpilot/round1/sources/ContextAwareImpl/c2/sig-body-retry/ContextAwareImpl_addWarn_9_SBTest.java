package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addWarn_9_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: create a ContextAwareImpl with a dummy origin (required constructor argument)
        ContextAwareImpl impl = new ContextAwareImpl(null, new Object());

        // Mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        impl.setContext(mockContext);

        // The exception and message we will pass to addWarn
        RuntimeException exception = new RuntimeException("boom");
        String message = "warn message";

        // Act: invoke the method under test
        impl.addWarn(message, exception);

        // Assert: verify that a WarnStatus with the correct data was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        WarnStatus warnStatus = (WarnStatus) capturedStatus;

        assertEquals("Message should match", message, warnStatus.getMessage());
        assertSame("Origin should be the ContextAwareImpl instance", impl, warnStatus.getOrigin());
        assertSame("Throwable should be the same instance passed in", exception, warnStatus.getThrowable());
    }
}
