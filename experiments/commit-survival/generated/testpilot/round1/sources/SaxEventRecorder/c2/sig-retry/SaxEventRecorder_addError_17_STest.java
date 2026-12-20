package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_addError_17_STest {

    @Test
    public void testAddError() {
        // Arrange: mock Context, its StatusManager and the required ElementPath
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);

        // Create the recorder using the constructor that accepts Context and ElementPath
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockElementPath);

        // The error we will pass to addError
        RuntimeException cause = new RuntimeException("boom");

        // Act: invoke the method under test
        recorder.addError("test error message", cause);

        // Assert: verify that a status was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();

        // The status should be an ErrorStatus with the correct message, throwable and origin
        assertThat(capturedStatus, instanceOf(ErrorStatus.class));
        assertThat(capturedStatus.getMessage(), is("test error message"));
        assertThat(capturedStatus.getThrowable(), sameInstance(cause));
        assertThat(capturedStatus.getOrigin(), sameInstance(recorder));
    }
}
