package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.SAXParseException;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_warning_16_SBTest {

    @Test
    public void testWarning() throws Exception {
        // Arrange: create a recorder with a real context so we can inspect the generated status
        ContextBase context = new ContextBase();
        // SaxEventRecorder does not have a no‑arg constructor; use the one that accepts a Context
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // The constructor already sets the context, so an explicit setContext call is unnecessary

        // Create a SAXParseException with known line/column numbers
        SAXParseException spe = new SAXParseException("test warning", null, null, 10, 20);

        // Act: invoke the method under test
        recorder.warning(spe);

        // Assert: a single WARN status should have been added with the expected message and exception
        // The StatusManager is obtained from the Context used by the recorder
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        assertEquals("Exactly one status should be recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertEquals("The status level must be WARN", Status.WARN, status.getLevel());

        String expectedMessage = CoreConstants.XML_PARSING
                + " - Parsing warning on line 10 and column 20";
        assertEquals("The warning message should contain line/column info", expectedMessage, status.getMessage());

        assertSame("The throwable attached to the status must be the original exception", spe, status.getThrowable());
    }
}
