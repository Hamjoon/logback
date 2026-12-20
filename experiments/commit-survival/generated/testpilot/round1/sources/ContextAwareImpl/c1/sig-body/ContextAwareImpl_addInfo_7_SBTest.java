package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addInfo_7_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: create mocks for Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the ContextAwareImpl with a known origin
        String expectedOrigin = "myOrigin";
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, expectedOrigin);

        // The message and throwable we will pass to addInfo
        String expectedMessage = "test message";
        Throwable expectedThrowable = new RuntimeException("boom");

        // Act: invoke the method under test
        impl.addInfo(expectedMessage, expectedThrowable);

        // Assert: verify that a single InfoStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match", expectedMessage, capturedStatus.getMessage());
        assertEquals("Origin should match", expectedOrigin, capturedStatus.getOrigin());
        assertSame("Throwable should be the same instance", expectedThrowable, capturedStatus.getThrowable());
    }
}
