package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextAwareImpl_addError_10_STest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the ContextAwareImpl under test.
        // The constructor requires both a Context and an origin object.
        // We use the test instance (this) as the origin so we can verify it later.
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, this);

        // Act: invoke addError with a test message
        String testMessage = "boom";
        impl.addError(testMessage);

        // Assert: verify that a Status was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("Status should not be null", capturedStatus);
        assertThat("Status should be an ErrorStatus", capturedStatus, instanceOf(ErrorStatus.class));
        assertEquals("Message should match the one passed to addError", testMessage, capturedStatus.getMessage());
        assertSame("Origin of the status should be the test instance", this, capturedStatus.getOrigin());
    }
}
