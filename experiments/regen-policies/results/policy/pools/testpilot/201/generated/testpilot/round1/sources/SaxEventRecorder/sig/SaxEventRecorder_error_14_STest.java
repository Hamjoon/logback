package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_error_14_STest {

    @Test
    public void testError() throws SAXException {
        // Arrange – create a mock Context that returns a real StatusManager
        Context mockContext = Mockito.mock(Context.class);
        BasicStatusManager statusManager = new BasicStatusManager();
        Mockito.when(mockContext.getStatusManager()).thenReturn(statusManager);

        // ContextAwareImpl is needed for SaxEventRecorder constructor
        ContextAwareImpl ca = new ContextAwareImpl();
        ca.setContext(mockContext);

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

        // Act – invoke the method under test
        recorder.error(spe);

        // Assert – a single ErrorStatus should have been added to the StatusManager
        List<Status> statuses = statusManager.getCopyOfStatusList();
        assertEquals("Exactly one status should be recorded", 1, statuses.size());

        Status recorded = statuses.get(0);
        assertTrue("Recorded status should be an ErrorStatus", recorded instanceof ErrorStatus);
        assertEquals("Status level should be ERROR", Status.ERROR, recorded.getLevel());

        // The message should contain the original SAXParseException message
        assertThat(recorded.getMessage(), org.hamcrest.Matchers.containsString("test parsing error"));

        // The throwable stored in the status must be the same instance we passed
        assertSame("Throwable stored in status must be the original SAXParseException", spe, recorded.getThrowable());
    }
}
