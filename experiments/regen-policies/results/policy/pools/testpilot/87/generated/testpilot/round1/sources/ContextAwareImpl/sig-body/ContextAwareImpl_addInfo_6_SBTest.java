package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addInfo_6_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the ContextAwareImpl and inject the mocked Context
        ContextAwareImpl impl = new ContextAwareImpl();
        impl.setContext(mockContext);

        // Act: call addInfo with a test message
        String testMessage = "Test info message";
        impl.addInfo(testMessage);

        // Assert: verify that an InfoStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match the one passed to addInfo", testMessage, capturedStatus.getMessage());
        assertSame("Origin should be the ContextAwareImpl instance", impl, capturedStatus.getOrigin());
    }
}
