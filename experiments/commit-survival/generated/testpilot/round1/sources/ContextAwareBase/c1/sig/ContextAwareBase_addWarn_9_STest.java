package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareBase_addWarn_9_STest {

    @Test
    public void testAddWarn() {
        // Arrange: mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Instance under test
        ContextAwareBase base = new ContextAwareBase();
        base.setContext(mockContext);

        // The warning message and exception to be logged
        String warningMessage = "Something went wrong";
        RuntimeException exception = new RuntimeException("test exception");

        // Act: invoke the method under test
        base.addWarn(warningMessage, exception);

        // Assert: capture the Status that was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", captured instanceof WarnStatus);
        WarnStatus warnStatus = (WarnStatus) captured;

        assertEquals("Message should match", warningMessage, warnStatus.getMessage());
        assertSame("Throwable should be the same instance", exception, warnStatus.getThrowable());
        assertSame("Origin should be the ContextAwareBase instance", base, warnStatus.getOrigin());
    }
}
