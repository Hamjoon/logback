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
import static org.hamcrest.Matchers.instanceOf;

public class ContextAwareBase_addError_10_SBTest {

    @Test
    public void testAddError() {
        // Create a concrete instance of ContextAwareBase (anonymous subclass)
        ContextAwareBase base = new ContextAwareBase() {};

        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Wire the mock context into the base instance
        base.setContext(mockContext);

        // The message we will pass to addError
        String errorMessage = "Something went wrong";

        // Invoke the method under test
        base.addError(errorMessage);

        // Capture the Status that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).addStatus(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();

        // Verify that the captured status is an ErrorStatus with the correct message and origin
        assertThat(capturedStatus, instanceOf(ErrorStatus.class));
        assertEquals(errorMessage, capturedStatus.getMessage());
        assertSame(base, capturedStatus.getOrigin());
    }
}
