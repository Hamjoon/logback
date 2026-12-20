package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.SAXParseException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventRecorder_warning_15_STest {

    @Test
    public void testWarning() {
        // Arrange: create mocks for Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the recorder and inject the mocked context
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(mockContext);

        // Create a SAXParseException to pass to the warning method
        SAXParseException spe = new SAXParseException(
                "test warning message",   // message
                "publicId",               // publicId
                "systemId",               // systemId
                10,                       // lineNumber
                20);                      // columnNumber

        // Act: invoke the method under test
        recorder.warning(spe);

        // Assert: verify that a WarnStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("A status should have been added", capturedStatus);
        assertTrue("The status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        assertEquals("The status level should be WARN", Status.WARN, capturedStatus.getLevel());
        assertSame("The throwable stored in the status should be the original exception", spe,
                capturedStatus.getThrowable());

        // Additionally, check that the message contains the original exception message
        assertThat(capturedStatus.getMessage(), org.hamcrest.Matchers.containsString("test warning message"));
    }
}
