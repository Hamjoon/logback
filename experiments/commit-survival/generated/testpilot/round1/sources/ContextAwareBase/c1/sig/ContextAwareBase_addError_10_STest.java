package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareBase_addError_10_STest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the object under test and inject the mocked context
        ContextAwareBase base = new ContextAwareBase();
        base.setContext(mockContext);

        // Act: invoke the method under test
        String errorMessage = "Something went wrong";
        base.addError(errorMessage);

        // Assert: verify that an ErrorStatus with the correct data was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Status should be an instance of ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertEquals("Message should match the one supplied to addError", errorMessage, capturedStatus.getMessage());
        assertSame("Origin of the status should be the ContextAwareBase instance", base, capturedStatus.getOrigin());
    }
}
