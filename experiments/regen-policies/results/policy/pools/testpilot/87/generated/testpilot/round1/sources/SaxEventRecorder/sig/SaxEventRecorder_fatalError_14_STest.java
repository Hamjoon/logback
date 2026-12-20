package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SaxEventRecorder#fatalError(SAXParseException)}.
 */
public class SaxEventRecorder_fatalError_14_STest {

    @Test
    public void testFatalError() throws Exception {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the recorder and inject the mocked context
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(mockContext);

        // Create a SAXParseException to pass to fatalError
        SAXParseException spe = new SAXParseException(
                "boom",          // message
                "publicId",      // publicId
                "systemId",      // systemId
                10,              // lineNumber
                20);             // columnNumber

        // Act & Assert: fatalError must re‑throw the same exception
        try {
            recorder.fatalError(spe);
            fail("Expected SAXException to be thrown");
        } catch (SAXException e) {
            // The method is specified to throw the same exception instance
            assertSame("The thrown exception should be the original one", spe, e);
        }

        // Verify that a Status containing the exception was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("A Status should have been recorded", capturedStatus);
        // The message should indicate a fatal error
        assertThat(capturedStatus.getMessage(), containsString("Fatal"));
        // The throwable attached to the Status must be the original exception
        assertSame("The Status should contain the original SAXParseException",
                spe, capturedStatus.getThrowable());
    }
}
