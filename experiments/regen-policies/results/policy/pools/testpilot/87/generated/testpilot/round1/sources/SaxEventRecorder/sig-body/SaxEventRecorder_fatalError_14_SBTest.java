package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.SAXParseException;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

public class SaxEventRecorder_fatalError_14_SBTest {

    @Test
    public void testFatalError() throws Exception {
        // Arrange: create a context and a recorder bound to it
        ContextBase context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(context);

        // Create a SAXParseException with known line/column numbers
        SAXParseException spe = new SAXParseException(
                "boom",          // message
                "publicId",      // publicId
                "systemId",      // systemId
                10,              // line number
                20);             // column number

        // Act: invoke the method under test
        recorder.fatalError(spe);

        // Assert: two error statuses should have been recorded
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertEquals(2, statuses.size());

        String firstMessage = statuses.get(0).getMessage();
        String secondMessage = statuses.get(1).getMessage();

        String expectedFirst = CoreConstants.XML_PARSING
                + " - Parsing fatal error on line 10 and column 20";

        assertThat(firstMessage, equalTo(expectedFirst));
        assertThat(secondMessage, equalTo(spe.toString()));
    }
}
