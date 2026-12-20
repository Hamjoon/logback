package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareImpl_addInfo_6_STest {

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ContextAwareImpl requires a Context and an origin object in its constructor
        Object origin = new Object();
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);

        String testMessage = "sample info message";

        // Act: invoke the method under test
        impl.addInfo(testMessage);

        // Assert: verify that a single InfoStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match the one passed to addInfo", testMessage, capturedStatus.getMessage());
        assertSame("Origin of the status should be the ContextAwareImpl instance", impl, capturedStatus.getOrigin());
    }
}
