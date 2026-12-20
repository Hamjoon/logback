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
import static org.hamcrest.Matchers.*;

public class ContextAwareBase_addError_11_SBTest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and StatusManager
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Use an anonymous subclass so that getDeclaredOrigin() returns a distinct class name
        ContextAwareBase base = new ContextAwareBase() {};
        base.setContext(mockContext);

        String testMessage = "test error message";
        IllegalArgumentException testException = new IllegalArgumentException("bad argument");

        // Act: invoke the method under test
        base.addError(testMessage, testException);

        // Assert: capture the Status that was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus, instanceOf(ErrorStatus.class));
        assertEquals(testMessage, capturedStatus.getMessage());
        assertEquals(base.getDeclaredOrigin(), capturedStatus.getOrigin());

        // The throwable is stored only in ErrorStatus, so cast safely
        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertSame(testException, errorStatus.getThrowable());
    }
}
