package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.SAXParseException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventRecorder_warning_15_SBTest {

    @Test
    public void testWarning() throws Exception {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Mock ElementPath (required by the constructor)
        ElementPath mockElementPath = mock(ElementPath.class);

        // Create the recorder using the constructor that accepts Context and ElementPath
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockElementPath);

        // Create a SAXParseException with known line/column numbers
        SAXParseException spe = new SAXParseException(
                "dummy message",   // message
                "publicId",        // publicId
                "systemId",        // systemId
                10,                // line number
                20                 // column number
        );

        // Act: invoke the method under test
        recorder.warning(spe);

        // Assert: a WARN status was added with the correct message and throwable
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("Status should not be null", capturedStatus);
        assertEquals("Status level should be WARN", Status.WARN, capturedStatus.getLevel());

        String expectedMessage = CoreConstants.XML_PARSING
                + " - Parsing warning on line " + spe.getLineNumber()
                + " and column " + spe.getColumnNumber();

        assertEquals("Status message should match expected format", expectedMessage, capturedStatus.getMessage());
        assertSame("Throwable attached to status should be the original SAXParseException", spe, capturedStatus.getThrowable());
    }
}
