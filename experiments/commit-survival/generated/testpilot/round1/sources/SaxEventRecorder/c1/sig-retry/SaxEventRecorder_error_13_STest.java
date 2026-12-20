package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.SAXParseException;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_error_13_STest {

    @Test
    public void testError() throws Exception {
        // Arrange: create a fresh context (which provides a SimpleStatusManager internally)
        ContextBase context = new ContextBase();

        // SaxEventRecorder does not have a no‑arg constructor; it requires a Context (and optionally an ElementPath)
        SaxEventRecorder recorder = new SaxEventRecorder(context, new ElementPath());

        // Create a SAXParseException to feed to the error method
        SAXParseException spe = new SAXParseException(
                "test parsing error",   // message
                "publicId",             // publicId
                "systemId",             // systemId
                10,                     // lineNumber
                20,                     // columnNumber
                new IllegalArgumentException("cause") // underlying cause
        );

        // Act: invoke the method under test
        recorder.error(spe);

        // Assert: a single error status should have been recorded in the context's status manager
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        assertThat("Exactly one status should be recorded", statusList, hasSize(1));

        Status status = statusList.get(0);
        assertThat("Status level must be ERROR", status.getLevel(), equalTo(Status.ERROR));
        assertThat("Status message should contain the original SAXParseException message",
                status.getMessage(), containsString("test parsing error"));
        assertThat("The throwable attached to the status must be the same SAXParseException",
                status.getThrowable(), sameInstance(spe));
    }
}
