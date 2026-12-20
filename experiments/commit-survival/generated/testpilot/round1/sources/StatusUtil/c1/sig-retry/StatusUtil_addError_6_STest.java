package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusUtil_addError_6_STest {

    @Test
    public void testAddError() {
        // Arrange: mock a ContextAware that returns a mocked Context and StatusManager
        ContextAware caller = Mockito.mock(ContextAware.class);
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);

        Mockito.when(caller.getContext()).thenReturn(context);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        String message = "Test error message";
        IllegalArgumentException cause = new IllegalArgumentException("test cause");

        // Act: invoke the method under test (addError is an instance method)
        StatusUtil statusUtil = new StatusUtil();
        statusUtil.addError(caller, message, cause);

        // Assert: verify that a Status with the expected properties was added
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(statusManager).add(captor.capture());

        Status captured = captor.getValue();
        assertEquals("Message should be propagated", message, captured.getMessage());
        assertEquals("Throwable should be propagated", cause, captured.getThrowable());
        assertEquals("Level should be ERROR", Status.ERROR, captured.getLevel());
        assertEquals("Origin should be the caller", caller, captured.getOrigin());
    }
}
