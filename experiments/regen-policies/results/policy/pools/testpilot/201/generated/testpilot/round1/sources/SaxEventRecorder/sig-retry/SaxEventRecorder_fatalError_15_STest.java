package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_fatalError_15_STest {

    @Test
    public void testFatalError() {
        // Arrange: create a recorder with a real Context so we can inspect the generated Status objects
        ContextBase context = new ContextBase();
        // SaxEventRecorder does not have a no‑arg constructor; use the constructor that accepts a Context
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        recorder.setContext(context);

        // Create a SAXParseException that will be passed to fatalError
        SAXParseException spe = new SAXParseException(
                "boom!",          // message
                "publicId",       // publicId
                "systemId",       // systemId
                10,               // lineNumber
                20);              // columnNumber

        // Act & Assert: fatalError must re‑throw the same exception
        try {
            recorder.fatalError(spe);
            fail("Expected a SAXException to be thrown");
        } catch (SAXException e) {
            // The method is declared to throw SAXException; Logback re‑throws the original exception
            assertSame("The thrown exception should be the original SAXParseException", spe, e);
        }

        // Verify: a Status with level ERROR and the same throwable must have been added to the context
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertFalse("Status list should not be empty after fatalError", statusList.isEmpty());

        boolean found = false;
        for (Status status : statusList) {
            if (status.getLevel() == Status.ERROR && status.getThrowable() == spe) {
                found = true;
                // optional: also check that the message mentions a fatal error
                assertTrue("Error message should contain the word 'Fatal'",
                        status.getMessage() != null && status.getMessage().toLowerCase().contains("fatal"));
                break;
            }
        }
        assertTrue("A Status with level ERROR and the original exception should be recorded", found);
    }
}
