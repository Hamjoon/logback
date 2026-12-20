package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.SAXParseException;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_fatalError_14_SBTest {

    @Test
    public void testFatalError() throws Exception {
        // Arrange: create a recorder with a real context so we can inspect the generated Status objects
        Context context = new ContextBase();
        // SaxEventRecorder does not have a no‑arg constructor; use the constructor that accepts a Context
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Create a SAXParseException with known line/column numbers and a message
        SAXParseException spe = new SAXParseException("boom", null, null, 10, 20);

        // Act: invoke the method under test
        recorder.fatalError(spe);

        // Assert: two error Status objects should have been added to the context's StatusManager
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();

        // Filter only ERROR level entries (the recorder adds errors via addError)
        List<Status> errorStatuses = statusList.stream()
                .filter(s -> s.getLevel() == Status.ERROR)
                .toList();

        assertThat("Exactly two error statuses should be recorded", errorStatuses, hasSize(2));

        // First error message should contain the XML_PARSING prefix and line/column info
        // The constant XML_PARSING is not accessible from the test, so we use its expected literal value.
        String firstMsg = errorStatuses.get(0).getMessage();
        assertThat(firstMsg, allOf(
                containsString("XML parsing"),
                containsString("line 10"),
                containsString("column 20")
        ));

        // Second error message should be the exception's toString()
        String secondMsg = errorStatuses.get(1).getMessage();
        assertThat(secondMsg, is(spe.toString()));
    }
}
