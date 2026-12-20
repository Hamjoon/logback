package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addError_11_SBTest {

    @Test
    public void testAddError() {
        // Create the ContextAwareImpl instance (origin is the test instance itself).
        // The constructor expects a Context and an origin object; we pass null for the
        // Context because we will set a mock context later via setContext().
        ContextAwareImpl contextAware = new ContextAwareImpl(null, this);

        // Mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Attach the mocked context
        contextAware.setContext(mockContext);

        // Prepare an exception to pass
        RuntimeException exception = new RuntimeException("boom");

        // Invoke the method under test
        contextAware.addError("test message", exception);

        // Capture the Status that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();

        // Verify that the captured status is an ErrorStatus with the expected properties
        assertTrue("Status should be an instance of ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertEquals("Message should match", "test message", capturedStatus.getMessage());
        assertSame("Throwable should be the same instance passed in",
                exception, ((ErrorStatus) capturedStatus).getThrowable());
        assertSame("Origin should be the ContextAwareImpl instance",
                contextAware, capturedStatus.getOrigin());
    }
}
