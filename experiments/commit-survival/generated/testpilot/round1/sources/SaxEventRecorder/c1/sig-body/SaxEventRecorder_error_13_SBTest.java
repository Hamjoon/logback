package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class SaxEventRecorder_error_13_SBTest {

    @Test
    public void testError() throws SAXException {
        // Arrange – mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the recorder and inject the mocked context
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(mockContext);

        // Create a SAXParseException with known line/column numbers
        SAXParseException spe = new SAXParseException(
                "boom",          // message
                "publicId",      // publicId
                "systemId",      // systemId
                10,              // lineNumber
                20);             // columnNumber

        // Act – invoke the method under test
        recorder.error(spe);

        // Assert – two error Status objects must have been added
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(2)).add(captor.capture());

        // Verify the first error message contains the formatted XML parsing info
        String firstMessage = captor.getAllValues().get(0).getMessage();
        assertThat(firstMessage, containsString(CoreConstants.XML_PARSING));
        assertThat(firstMessage,
                containsString("Parsing error on line 10 and column 20"));

        // Verify the second error message is exactly spe.toString()
        String secondMessage = captor.getAllValues().get(1).getMessage();
        assertEquals(spe.toString(), secondMessage);
    }
}
