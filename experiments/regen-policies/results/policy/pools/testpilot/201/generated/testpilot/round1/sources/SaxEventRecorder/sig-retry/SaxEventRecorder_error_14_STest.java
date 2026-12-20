package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;

public class SaxEventRecorder_error_14_STest {

    @Test
    public void testError() throws SAXException {
        // ----- Arrange -------------------------------------------------------
        // Mock a Context that returns a mocked StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ContextAwareImpl (the constructor in recent Logback versions needs a Context
        // and an origin object)
        ContextAwareImpl ca = new ContextAwareImpl(mockContext, this);

        // Create the recorder under test
        SaxEventRecorder recorder = new SaxEventRecorder(ca);

        // Build a SAXParseException with a distinct message and cause
        Exception cause = new Exception("inner cause");
        SAXParseException spe = new SAXParseException(
                "test parsing error",   // message
                "publicId",             // publicId
                "systemId",             // systemId
                10,                     // lineNumber
                20,                     // columnNumber
                cause);                 // underlying exception

        // ----- Act -----------------------------------------------------------
        recorder.error(spe);

        // ----- Assert --------------------------------------------------------
        // Capture the Status that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).addStatus(statusCaptor.capture());

        Status recorded = statusCaptor.getValue();
        assertTrue("Recorded status should be an ErrorStatus", recorded instanceof ErrorStatus);
        assertEquals("Status level should be ERROR", Status.ERROR, recorded.getLevel());

        // The message should contain the original SAXParseException message
        assertThat(recorded.getMessage(), containsString("test parsing error"));

        // The throwable stored in the status must be the same instance we passed
        assertSame("Throwable stored in status must be the original SAXParseException",
                spe, recorded.getThrowable());
    }
}
