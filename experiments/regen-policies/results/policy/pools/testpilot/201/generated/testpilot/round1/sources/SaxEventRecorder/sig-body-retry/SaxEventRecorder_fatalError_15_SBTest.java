package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.SAXParseException;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class SaxEventRecorder_fatalError_15_SBTest {

    @Test
    public void testFatalError() throws Exception {
        // Arrange: create a recorder with a real context using the proper constructor
        ContextBase context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context); // <-- use the Context‑accepting ctor

        // Create a SAXParseException with known line/column numbers
        int line = 10;
        int column = 20;
        SAXParseException spe = new SAXParseException("boom", "publicId", "systemId", line, column);

        // Act: invoke the method under test
        recorder.fatalError(spe);

        // Assert: two error statuses have been added to the context's status manager
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertThat("Exactly two status entries should be recorded", statusList, hasSize(2));

        // First status: formatted message containing XML_PARSING and location info
        Status first = statusList.get(0);
        assertThat(first.getLevel(), is(Status.ERROR));
        assertThat(first.getMessage(),
                allOf(
                        containsString(CoreConstants.XML_PARSING),
                        containsString("Parsing fatal error on line " + line + " and column " + column)
                ));

        // Second status: the exception's toString()
        Status second = statusList.get(1);
        assertThat(second.getLevel(), is(Status.ERROR));
        assertThat(second.getMessage(), is(spe.toString()));
    }
}
