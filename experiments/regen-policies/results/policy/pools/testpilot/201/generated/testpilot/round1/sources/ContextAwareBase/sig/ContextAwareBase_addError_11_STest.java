package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareBase_addError_11_STest {

    @Test
    public void testAddError() {
        // Arrange: create a ContextAwareBase and inject a mocked Context/StatusManager
        ContextAwareBase base = new ContextAwareBase();

        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        base.setContext(mockContext);

        RuntimeException exception = new RuntimeException("boom");

        // Act: invoke the method under test
        base.addError("error occurred", exception);

        // Assert: verify that an ErrorStatus with the correct data was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertEquals("error occurred", capturedStatus.getMessage());
        assertSame("Origin of the status should be the ContextAwareBase instance", base, capturedStatus.getOrigin());

        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertSame("Throwable stored in the ErrorStatus should be the one passed in", exception, errorStatus.getThrowable());
    }
}
