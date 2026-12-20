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

public class ContextAwareImpl_addError_11_SBTest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ContextAwareImpl does not have a no‑arg constructor; use the (Context, Object) ctor
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, new Object());

        String testMessage = "test error message";
        RuntimeException testException = new RuntimeException("boom");

        // Act: invoke the method under test
        contextAware.addError(testMessage, testException);

        // Assert: verify that an ErrorStatus was added to the StatusManager with correct details
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus, instanceOf(ErrorStatus.class));
        assertEquals(testMessage, capturedStatus.getMessage());
        assertEquals(testException, capturedStatus.getThrowable());
        assertSame(contextAware, capturedStatus.getOrigin());
    }
}
