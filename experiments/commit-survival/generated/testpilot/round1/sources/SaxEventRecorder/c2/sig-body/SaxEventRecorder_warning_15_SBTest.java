package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.SAXParseException;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_warning_15_SBTest {

    @Test
    public void testWarning() throws Exception {
        // Arrange: create a real Context and a SaxEventRecorder bound to it
        ContextBase context = new ContextBase();
        ContextAwareImpl contextAware = new ContextAwareImpl(context, "recorder");
        SaxEventRecorder recorder = new SaxEventRecorder(contextAware);

        // Create a SAXParseException with known line/column numbers
        SAXParseException spe = new SAXParseException(
                "test warning",   // message
                null,             // publicId
                null,             // systemId
                10,               // lineNumber
                20                // columnNumber
        );

        // Act: invoke the method under test
        recorder.warning(spe);

        // Assert: a single warning status should have been added to the context
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should be recorded", 1, statusList.size());

        Status status = statusList.get(0);
        // The status must be a warning (level WARN == 1)
        assertEquals("Status level should be WARN", Status.WARN, status.getLevel());

        // Verify the message format
        String expectedMessage = CoreConstants.XML_PARSING
                + " - Parsing warning on line 10 and column 20";
        assertEquals("Warning message should match expected format",
                expectedMessage, status.getMessage());

        // Verify that the original exception is attached
        assertSame("The throwable attached to the status should be the original exception",
                spe, status.getThrowable());
    }
}
