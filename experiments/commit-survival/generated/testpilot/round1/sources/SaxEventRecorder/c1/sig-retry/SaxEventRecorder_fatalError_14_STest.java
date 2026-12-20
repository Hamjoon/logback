package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class SaxEventRecorder_fatalError_14_STest {

    @Test
    public void testFatalError() throws Exception {
        // Arrange – create a recorder with a mocked Context/StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Use the constructor that accepts a Context
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Create a SAXParseException to pass to fatalError
        SAXParseException spe = new SAXParseException(
                "boom",               // message
                null,                 // publicId
                null,                 // systemId
                5,                    // lineNumber
                10);                  // columnNumber

        // Act – invoke fatalError and capture the thrown exception
        SAXException thrown = null;
        try {
            recorder.fatalError(spe);
            fail("Expected SAXException to be thrown");
        } catch (SAXException e) {
            thrown = e;
        }

        // Assert – the same exception should be re‑thrown
        assertSame("fatalError should re‑throw the supplied SAXParseException", spe, thrown);

        // Verify that a Status with level ERROR was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("A Status should have been recorded", capturedStatus);
        // The message should contain an indication that this is a fatal error
        assertThat(capturedStatus.getMessage(), containsString("Fatal error"));
        // The underlying throwable should be the original SAXParseException
        assertSame("The Status should wrap the original exception", spe, capturedStatus.getThrowable());
    }
}
