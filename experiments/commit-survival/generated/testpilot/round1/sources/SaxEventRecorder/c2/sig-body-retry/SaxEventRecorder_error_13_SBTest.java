package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.SAXParseException;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_error_13_SBTest {

    @Test
    public void testError() throws Exception {
        // Arrange: create a context and a recorder bound to that context
        Context context = new ContextBase();
        // SaxEventRecorder does not have a no‑arg constructor; use the one that accepts a Context
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Create a SAXParseException with known line/column numbers
        SAXParseException spe = new SAXParseException("boom", "publicId", "systemId", 10, 20);

        // Act: invoke the method under test
        recorder.error(spe);

        // Assert: two error statuses must have been added
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Two error statuses should be recorded", 2, statusList.size());

        String expectedFirstMessage = CoreConstants.XML_PARSING
                + " - Parsing error on line 10 and column 20";
        assertEquals("First error message is incorrect", expectedFirstMessage,
                statusList.get(0).getMessage());

        assertEquals("Second error message should be the exception's toString()",
                spe.toString(), statusList.get(1).getMessage());

        // Both statuses must be of error level (Status.ERROR == 0)
        assertEquals("First status should be an error", Status.ERROR, statusList.get(0).getLevel());
        assertEquals("Second status should be an error", Status.ERROR, statusList.get(1).getLevel());
    }
}
