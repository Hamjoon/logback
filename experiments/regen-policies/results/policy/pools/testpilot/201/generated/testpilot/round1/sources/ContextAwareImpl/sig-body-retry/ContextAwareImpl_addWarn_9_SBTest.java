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
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        String origin = "myOrigin";
        // ContextAwareImpl requires a Context and an origin object in its constructor
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, origin);

        String msg = "warn message";
        RuntimeException ex = new RuntimeException("test");

        // Act
        contextAware.addWarn(msg, ex);

        // Assert
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(captor.capture());

        Status captured = captor.getValue();
        assertTrue("Captured status should be a WarnStatus", captured instanceof WarnStatus);
        WarnStatus warnStatus = (WarnStatus) captured;

        assertEquals("Message should match", msg, warnStatus.getMessage());
        assertEquals("Origin should match", origin, warnStatus.getOrigin());
        assertSame("Throwable should be the same instance", ex, warnStatus.getThrowable());
    }
}
