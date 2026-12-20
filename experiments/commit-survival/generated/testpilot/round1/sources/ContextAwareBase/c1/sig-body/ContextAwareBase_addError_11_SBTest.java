package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareBase_addError_11_SBTest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of ContextAwareBase (anonymous subclass)
        ContextAwareBase instance = new ContextAwareBase() {
        };
        instance.setContext(mockContext);

        String expectedMessage = "Error occurred";
        RuntimeException expectedThrowable = new RuntimeException("boom");

        // Act: invoke the method under test
        instance.addError(expectedMessage, expectedThrowable);

        // Assert: verify that an ErrorStatus with the correct data was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertEquals("Message should match", expectedMessage, capturedStatus.getMessage());
        assertSame("Origin should be the ContextAwareBase instance", instance, capturedStatus.getOrigin());

        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertEquals("Throwable should match", expectedThrowable, errorStatus.getThrowable());
    }
}
