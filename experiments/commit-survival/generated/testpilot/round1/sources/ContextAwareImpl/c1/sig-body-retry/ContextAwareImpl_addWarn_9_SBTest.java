package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareImpl_addWarn_9_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange
        String msg = "warning message";
        RuntimeException ex = new RuntimeException("boom");

        // mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // origin object for ContextAwareImpl
        Object origin = new Object();

        // create the ContextAwareImpl under test using the constructor that accepts Context and origin
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);

        // Act
        impl.addWarn(msg, ex);

        // Assert
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", captured instanceof WarnStatus);
        WarnStatus warnStatus = (WarnStatus) captured;

        assertEquals("Message should match", msg, warnStatus.getMessage());
        assertSame("Origin should be the same object passed to ContextAwareImpl", origin, warnStatus.getOrigin());
        assertSame("Throwable should be the same instance passed to addWarn", ex, warnStatus.getThrowable());
    }
}
