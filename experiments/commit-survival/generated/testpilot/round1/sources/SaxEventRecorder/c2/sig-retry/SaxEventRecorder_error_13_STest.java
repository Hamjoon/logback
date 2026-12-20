package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.SAXParseException;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventRecorder_error_13_STest {

    @Test
    public void testError() throws Exception {
        // Arrange: create recorder with the required constructor arguments
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        ElementPath mockElementPath = mock(ElementPath.class);

        // SaxEventRecorder does not have a no‑arg constructor; use the (Context, ElementPath) one
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockElementPath);

        // (optional) set the context again – the constructor already stored it,
        // but calling the setter does not hurt and mirrors the original test intent
        recorder.setContext(mockContext);

        // Create a SAXParseException to pass to the error method
        SAXParseException spe = new SAXParseException(
                "boom!",          // message
                "publicId",       // publicId
                "systemId",       // systemId
                42,               // lineNumber
                13                // columnNumber
        );

        // Act: invoke the method under test
        recorder.error(spe);

        // Assert: verify that a Status with level ERROR was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("Status should not be null", capturedStatus);
        assertEquals("Status level should be ERROR", Status.ERROR, capturedStatus.getLevel());
        assertThat("Status message should contain the exception message",
                capturedStatus.getMessage(), containsString("boom!"));
        assertSame("The throwable stored in the Status should be the original exception",
                spe, capturedStatus.getThrowable());
    }
}
