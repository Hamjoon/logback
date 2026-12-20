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
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockManager);

        // Create the ContextAwareImpl under test
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, "testAware");

        // Act: invoke addInfo
        String testMessage = "Test info message";
        impl.addInfo(testMessage);

        // Assert: a single InfoStatus with the correct message and origin was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match the one passed to addInfo", testMessage, capturedStatus.getMessage());

        // In ContextAwareImpl the origin of a Status is the name supplied at construction,
        // not the ContextAwareImpl instance itself.
        assertEquals("Origin should be the name supplied to ContextAwareImpl",
                "testAware", capturedStatus.getOrigin());
    }
}
