package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.joran.spi.ElementPath;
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
        // Arrange – create mocks for Context, its StatusManager and ElementPath
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        ElementPath mockElementPath = mock(ElementPath.class);

        // Create the recorder using the constructor that accepts Context (and optionally ElementPath)
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);
        // If the two‑argument constructor is preferred, use:
        // SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockElementPath);

        // Build a SAXParseException to pass to fatalError
        SAXParseException spe = new SAXParseException("fatal parsing error", null);

        // Act – invoke fatalError and capture the thrown exception
        try {
            recorder.fatalError(spe);
            fail("Expected a SAXException to be thrown by fatalError");
        } catch (SAXException e) {
            // expected – continue to verification
            assertSame("The thrown exception should be the original SAXParseException",
                    spe, e);
        }

        // Assert – verify that a Status containing the exception was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus.getMessage(), containsString("fatal parsing error"));
        assertThat(capturedStatus.getThrowable(), sameInstance(spe));
    }
}
