package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextAwareImpl_addWarn_9_STest {

    @Test
    public void testAddWarn() {
        // Arrange
        String testMessage = "test warning message";
        RuntimeException testException = new RuntimeException("boom");

        // Mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // The origin object that ContextAwareImpl should record in the Status
        Object origin = new Object();

        // Create the object under test with the required constructor arguments
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);
        // (setContext is optional here because the constructor already stored the context,
        // but we keep it to mirror the original test flow)
        impl.setContext(mockContext);

        // Act
        impl.addWarn(testMessage, testException);

        // Assert
        // Capture the Status that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();

        // It must be a WarnStatus
        assertThat(capturedStatus, instanceOf(WarnStatus.class));

        // Verify the message, origin and throwable
        assertEquals(testMessage, capturedStatus.getMessage());
        assertSame(origin, capturedStatus.getOrigin());
        assertSame(testException, capturedStatus.getThrowable());
    }
}
