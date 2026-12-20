package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareBase_addError_10_SBTest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the object under test and inject the mocked context
        ContextAwareBase base = new ContextAwareBase();
        base.setContext(mockContext);

        String testMessage = "Test error message";

        // Act: invoke the method under test
        base.addError(testMessage);

        // Assert: verify that an ErrorStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an instance of ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertEquals("Message of the status should match the supplied message", testMessage, capturedStatus.getMessage());
        assertSame("Origin of the status should be the ContextAwareBase instance", base, capturedStatus.getOrigin());
    }
}
