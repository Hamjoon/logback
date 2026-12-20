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
        // Arrange – create mocks for Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of ContextAwareBase (it is not abstract)
        ContextAwareBase subject = new ContextAwareBase() {};
        subject.setContext(mockContext);

        // The throwable we will pass to addError
        IllegalArgumentException cause = new IllegalArgumentException("bad argument");

        // Act – invoke the method under test
        subject.addError("something went wrong", cause);

        // Assert – verify that a single ErrorStatus was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", captured instanceof ErrorStatus);

        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals("Message should be propagated", "something went wrong", errorStatus.getMessage());
        assertSame("Throwable should be the same instance", cause, errorStatus.getThrowable());
        assertSame("Origin should be the ContextAwareBase instance", subject, errorStatus.getOrigin());
    }
}
