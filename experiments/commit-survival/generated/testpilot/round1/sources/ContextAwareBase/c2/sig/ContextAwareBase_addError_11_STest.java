package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareBase_addError_11_STest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the object under test and inject the mocked context
        ContextAwareBase base = new ContextAwareBase();
        base.setContext(mockContext);

        // The message and throwable we will pass to addError
        String testMessage = "test error message";
        RuntimeException testException = new RuntimeException("boom");

        // Act: invoke the method under test
        base.addError(testMessage, testException);

        // Assert: verify that a single ErrorStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", captured instanceof ErrorStatus);

        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals("Message should match", testMessage, errorStatus.getMessage());
        assertEquals("Throwable should be the one supplied", testException, errorStatus.getThrowable());
        assertSame("Origin should be the ContextAwareBase instance", base, errorStatus.getOrigin());
    }
}
