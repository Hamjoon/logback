package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.xml.sax.SAXParseException;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_fatalError_14_SBTest {

    @Test
    public void testFatalError() throws Exception {
        // Arrange: create a recorder with a real context that stores statuses
        ContextBase context = new ContextBase();
        // SaxEventRecorder does not have a no‑arg constructor; use the one that accepts a Context
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Create a SAXParseException with known line/column and message
        SAXParseException spe = new SAXParseException("test error", null, null, 10, 20);

        // Act: invoke the method under test
        recorder.fatalError(spe);

        // Assert: two error statuses have been added
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly two statuses should be recorded", 2, statusList.size());

        // First status: formatted XML parsing error message
        Status first = statusList.get(0);
        assertTrue("First status should be an error", first instanceof ErrorStatus);
        // The constant XML_PARSING is not public; use its known literal value
        String expectedFirstMessage = "XML parsing"
                + " - Parsing fatal error on line " + spe.getLineNumber()
                + " and column " + spe.getColumnNumber();
        assertEquals("First error message does not match", expectedFirstMessage, first.getMessage());

        // Second status: the exception's toString()
        Status second = statusList.get(1);
        assertTrue("Second status should be an error", second instanceof ErrorStatus);
        assertEquals("Second error message should be the exception's toString()",
                spe.toString(), second.getMessage());
    }
}
