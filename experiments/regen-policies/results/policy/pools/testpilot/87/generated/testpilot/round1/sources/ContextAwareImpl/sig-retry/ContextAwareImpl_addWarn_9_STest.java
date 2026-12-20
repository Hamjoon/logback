package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addWarn_9_STest {

    @Test
    public void testAddWarn() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the ContextAwareImpl under test
        String componentName = "testName";
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, componentName);

        String warningMessage = "Something went wrong";
        Throwable cause = new IllegalStateException("illegal state");

        // Act: invoke the method under test
        impl.addWarn(warningMessage, cause);

        // Assert: a WarnStatus was added to the StatusManager with correct data
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        assertEquals("Message should match", warningMessage, capturedStatus.getMessage());

        // In ContextAwareImpl the origin of a Status is the component name, not the instance itself
        assertEquals("Origin should be the component name supplied to ContextAwareImpl",
                componentName, capturedStatus.getOrigin());

        // WarnStatus (via StatusBase) stores the throwable; verify it
        assertEquals("Throwable should be the one supplied", cause,
                ((WarnStatus) capturedStatus).getThrowable());
    }
}
