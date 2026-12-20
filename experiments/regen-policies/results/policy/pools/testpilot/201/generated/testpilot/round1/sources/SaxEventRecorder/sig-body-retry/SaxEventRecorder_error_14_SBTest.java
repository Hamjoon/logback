package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.SAXParseException;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_error_14_SBTest {

    @Test
    public void testError() throws Exception {
        // Arrange: create a fresh context and recorder
        ContextBase context = new ContextBase();
        // SaxEventRecorder does not have a no‑arg constructor; use the one that accepts a Context
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Create a SAXParseException with known line/column numbers
        SAXParseException spe = new SAXParseException(
                "boom",          // message
                "publicId",      // publicId
                "systemId",      // systemId
                10,              // line number
                20);             // column number

        // Act: invoke the method under test
        recorder.error(spe);

        // Assert: the context's status manager should contain exactly the two expected messages
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();

        assertThat("Two status entries should have been added", statusList, hasSize(2));

        String expectedFirstMessage = CoreConstants.XML_PARSING
                + " - Parsing error on line " + spe.getLineNumber()
                + " and column " + spe.getColumnNumber();

        String expectedSecondMessage = spe.toString();

        // The implementation adds the formatted message first, then the exception's toString()
        assertThat(statusList.get(0).getMessage(), is(expectedFirstMessage));
        assertThat(statusList.get(1).getMessage(), is(expectedSecondMessage));
    }
}
