package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.xml.sax.SAXParseException;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_warning_16_STest {

    @Test
    public void testWarning() throws Exception {
        // Arrange: create a recorder with a real Context that stores statuses
        ContextBase context = new ContextBase();
        // SaxEventRecorder does not have a no‑arg constructor; use the Context‑based one
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Create a SAXParseException that will be passed to warning()
        String message = "test warning";
        String publicId = null;
        String systemId = "test.xml";
        int lineNumber = 10;
        int columnNumber = 5;
        SAXParseException spe = new SAXParseException(message, publicId, systemId, lineNumber, columnNumber);

        // Act: invoke the method under test
        recorder.warning(spe);

        // Assert: a single WarnStatus should have been added to the context's StatusManager
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should be recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertTrue("Recorded status should be a WarnStatus", status instanceof WarnStatus);
        assertEquals("Status level should be WARN", Status.WARN, status.getLevel());

        // The message of the WarnStatus should contain the original exception message
        assertTrue("Status message should contain the exception message",
                status.getMessage().contains(message));

        // The throwable attached to the status should be the same SAXParseException instance
        assertSame("Throwable of the status should be the original SAXParseException", spe, status.getThrowable());
    }
}
