package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.SAXParseException;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_error_13_SBTest {

    @Test
    public void testError() throws Exception {
        // Arrange: create a recorder with a context
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(context);

        // Create a SAXParseException with known line/column numbers
        SAXParseException spe = new SAXParseException(
                "test parsing error",   // message
                null,                   // publicId
                null,                   // systemId
                10,                     // lineNumber
                20);                    // columnNumber

        // Act: invoke the error handling method
        recorder.error(spe);

        // Assert: two error statuses should have been added
        List<Status> statusList = recorder.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly two status entries should be recorded", 2, statusList.size());

        // First message: formatted XML parsing error
        String expectedFirst = CoreConstants.XML_PARSING +
                " - Parsing error on line " + spe.getLineNumber() +
                " and column " + spe.getColumnNumber();
        assertEquals("First error message should match the formatted XML parsing error",
                expectedFirst, statusList.get(0).getMessage());

        // Second message: the exception's toString()
        String expectedSecond = spe.toString();
        assertEquals("Second error message should be the exception's toString()",
                expectedSecond, statusList.get(1).getMessage());
    }
}
