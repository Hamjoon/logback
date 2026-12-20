package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareBase_addInfo_7_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ContextAwareBase is concrete; we can instantiate it via an anonymous subclass.
        ContextAwareBase base = new ContextAwareBase() {};
        base.setContext(mockContext);

        String testMessage = "test info message";
        RuntimeException testException = new RuntimeException("test cause");

        // Act
        base.addInfo(testMessage, testException);

        // Assert
        // Capture the Status that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match", testMessage, capturedStatus.getMessage());
        assertSame("Throwable should be the same instance", testException, capturedStatus.getThrowable());
        assertSame("Origin should be the ContextAwareBase instance", base, capturedStatus.getOrigin());
    }
}
