package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addInfo_7_STest {

    @Test
    public void testAddInfo() {
        // Arrange
        // ContextAwareImpl does not have a no‑arg constructor; it requires a Context and an origin object.
        // We can pass null for the initial Context (it will be replaced later) and any dummy object as the origin.
        ContextAwareImpl contextAware = new ContextAwareImpl(null, new Object());

        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAware.setContext(mockContext);

        String testMessage = "Test info message";
        RuntimeException testException = new RuntimeException("Test exception");

        // Act
        contextAware.addInfo(testMessage, testException);

        // Assert
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match the one passed to addInfo", testMessage, capturedStatus.getMessage());
        assertSame("Throwable should be the same instance passed to addInfo", testException, capturedStatus.getThrowable());
        assertSame("Origin of the status should be the ContextAwareImpl instance", contextAware, capturedStatus.getOrigin());
    }
}
