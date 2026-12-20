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
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, "testName");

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
        assertSame("Origin should be the ContextAwareImpl instance", impl, capturedStatus.getOrigin());

        // WarnStatus (via StatusBase) stores the throwable; verify it
        assertEquals("Throwable should be the one supplied", cause,
                ((WarnStatus) capturedStatus).getThrowable());
    }
}
