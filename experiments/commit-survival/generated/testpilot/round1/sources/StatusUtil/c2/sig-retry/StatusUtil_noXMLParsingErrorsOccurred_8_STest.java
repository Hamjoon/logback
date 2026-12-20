package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_noXMLParsingErrorsOccurred_8_STest {

    @Test
    public void testNoXMLParsingErrorsOccurred() {
        // Set up a fresh context and the utility under test
        ContextBase context = new ContextBase();
        StatusUtil util = new StatusUtil(context);

        // Define a threshold that is in the recent past
        long threshold = System.currentTimeMillis() - 1000L;

        // 1. No statuses at all → should report no XML parsing errors
        assertTrue(util.noXMLParsingErrorsOccurred(threshold));

        // 2. Add a non‑XML error → still should report no XML parsing errors
        context.getStatusManager().add(new ErrorStatus("Some other error", util));
        assertTrue(util.noXMLParsingErrorsOccurred(threshold));

        // 3. Add an XML‑related error after the threshold → should now report an error
        // Use the exact wording that StatusUtil looks for ("XML parsing error")
        context.getStatusManager().add(new ErrorStatus("XML parsing error", util));
        assertFalse(util.noXMLParsingErrorsOccurred(threshold));

        // 4. Use a threshold that is after the XML error timestamp → should report no errors
        long futureThreshold = System.currentTimeMillis() + 1000L;
        assertTrue(util.noXMLParsingErrorsOccurred(futureThreshold));
    }
}
