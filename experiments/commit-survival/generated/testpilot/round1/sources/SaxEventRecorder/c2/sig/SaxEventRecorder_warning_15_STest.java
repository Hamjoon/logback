package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.SAXParseException;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_warning_15_STest {

    @Test
    public void testWarning() throws Exception {
        // Arrange: create a real Context so we can inspect the generated Status objects
        ContextBase context = new ContextBase();

        // SaxEventRecorder does not have a public constructor that takes a Context,
        // it inherits ContextAwareImpl, so we set the context after construction.
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(context);

        // Create a SAXParseException that will be passed to the warning method
        SAXParseException spe = new SAXParseException(
                "test warning message",   // message
                "publicId",              // publicId (can be null)
                "systemId",               // systemId (can be null)
                10,                       // lineNumber
                20);                      // columnNumber

        // Act: invoke the method under test
        recorder.warning(spe);

        // Assert: a WARN level Status should have been added to the context's StatusManager
        // The StatusManager holds a copy of the list; we retrieve it for verification.
        assertThat("Status list should not be empty after warning()", 
                context.getStatusManager().getCopyOfStatusList(), not(empty()));

        // Find a status with level WARN and containing the exception message
        boolean found = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(status -> status.getLevel() == Status.WARN &&
                        status.getMessage() != null &&
                        status.getMessage().contains("test warning message"));

        assertThat("A WARN status containing the exception message must be present", 
                found, is(true));
    }
}
