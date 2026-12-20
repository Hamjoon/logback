package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class SaxEventRecorder_addWarn_21_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: create mocks for Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the recorder and inject the mocked context
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(mockContext);

        // Act: invoke the method under test
        String warningMessage = "test warning message";
        recorder.addWarn(warningMessage);

        // Assert: verify that a WARN Status was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("Status should not be null", capturedStatus);
        assertThat("Status level should be WARN",
                capturedStatus.getLevel(), is(Status.WARN));
        assertThat("Status message should contain the warning text",
                capturedStatus.getMessage(), containsString(warningMessage));
        // The status should be associated with the recorder as its origin
        assertThat("Origin of the status should be the recorder",
                capturedStatus.getOrigin(), sameInstance(recorder));
    }
}
