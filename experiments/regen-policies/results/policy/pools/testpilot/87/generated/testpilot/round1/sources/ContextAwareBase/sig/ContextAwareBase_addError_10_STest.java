package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

// ch.qos.logback.core.spi.ContextAwareBase
// public void addError(String msg)
public class ContextAwareBase_addError_10_STest {

    @Test
    public void testAddError() {
        // Create a concrete instance of ContextAwareBase (it is not abstract)
        ContextAwareBase base = new ContextAwareBase() {};

        // Mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Attach the mocked context to the base instance
        base.setContext(mockContext);

        // The message we want to log as an error
        String errorMessage = "Something went wrong";

        // Invoke the method under test
        base.addError(errorMessage);

        // Capture the Status that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();

        // Verify that the captured status is an ErrorStatus with the correct message and origin
        assertTrue("Status should be an instance of ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertEquals("Error message should match", errorMessage, capturedStatus.getMessage());
        assertSame("Origin of the status should be the ContextAwareBase instance", base, capturedStatus.getOrigin());
    }
}
