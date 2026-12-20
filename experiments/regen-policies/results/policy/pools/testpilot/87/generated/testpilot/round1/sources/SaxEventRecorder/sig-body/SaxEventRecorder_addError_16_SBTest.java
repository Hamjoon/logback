package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class SaxEventRecorder_addError_16_SBTest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the recorder and inject the mocked context
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(mockContext);

        // Act: invoke the method under test
        String errorMessage = "boom! something went wrong";
        recorder.addError(errorMessage);

        // Assert: verify that a Status was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        // It must be an ErrorStatus with the correct message and origin
        assertThat(captured, instanceOf(ErrorStatus.class));
        assertThat(captured.getMessage(), is(errorMessage));
        assertThat(captured.getOrigin(), sameInstance(recorder));
    }
}
