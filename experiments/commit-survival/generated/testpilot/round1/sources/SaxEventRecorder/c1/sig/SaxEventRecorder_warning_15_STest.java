package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.SAXParseException;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SaxEventRecorder#warning(SAXParseException)}.
 */
public class SaxEventRecorder_warning_15_STest {

    @Test
    public void testWarning() throws Exception {
        // Arrange: create recorder and attach a real Context so we can inspect the StatusManager
        SaxEventRecorder recorder = new SaxEventRecorder();
        ContextBase context = new ContextBase();
        recorder.setContext(context);

        // Create a SAXParseException with a distinctive message and location
        SAXParseException spe = new SAXParseException(
                "test warning message",   // message
                "publicId",               // publicId
                "systemId",               // systemId
                10,                       // lineNumber
                20);                      // columnNumber

        // Act: invoke the method under test
        recorder.warning(spe);

        // Assert: a single WARN status should have been recorded
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should be recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertEquals("The status level must be WARN", Status.WARN, status.getLevel());
        assertThat("The status message should contain the exception message",
                status.getMessage(), containsString("test warning message"));
        assertSame("The throwable attached to the status must be the original exception",
                spe, status.getThrowable());
    }
}
