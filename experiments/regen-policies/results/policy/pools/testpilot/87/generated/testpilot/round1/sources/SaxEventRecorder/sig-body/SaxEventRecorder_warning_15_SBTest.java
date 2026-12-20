package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.SAXParseException;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;

public class SaxEventRecorder_warning_15_SBTest {

    @Test
    public void testWarning() throws Exception {
        // Arrange: create a real Context so we can inspect the generated Status objects
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Create a SAXParseException with known line/column numbers
        SAXParseException spe = new SAXParseException(
                "dummy message",   // message
                "publicId",       // publicId
                "systemId",        // systemId
                10,                // lineNumber
                20                 // columnNumber
        );

        // Act: invoke the method under test
        recorder.warning(spe);

        // Assert: a single WARN status should have been added to the context's StatusManager
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertEquals("The status level should be WARN", Status.WARN, status.getLevel());

        // Expected message format:
        // CoreConstants.XML_PARSING + " - Parsing warning on line " + line + " and column " + column
        String expectedFragment = CoreConstants.XML_PARSING
                + " - Parsing warning on line 10 and column 20";
        assertThat("Status message should contain the expected fragment",
                status.getMessage(), containsString(expectedFragment));

        // The throwable attached to the status must be the same exception we passed
        assertSame("The throwable stored in the status must be the original SAXParseException",
                spe, status.getThrowable());
    }
}
