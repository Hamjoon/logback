package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_noXMLParsingErrorsOccurred_8_SBTest {

    @Test
    public void testNoXMLParsingErrorsOccurred() {
        // Arrange: create a context and a StatusUtil instance
        ContextBase context = new ContextBase();
        StatusUtil statusUtil = new StatusUtil(context);

        // Timestamps for the test
        long now = System.currentTimeMillis();
        long past = now - 1_000L;   // 1 second before now
        long future = now + 1_000L; // 1 second after now

        // 1) Add a non‑XML error that occurred before the threshold
        ErrorStatus nonXmlError = new ErrorStatus("Non‑XML error", new Object());
        nonXmlError.setTimestamp(past);
        statusUtil.add(nonXmlError);

        // 2) Add an XML parsing error that occurs after the threshold
        ErrorStatus xmlErrorAfter = new ErrorStatus("XML parsing error", new Object());
        xmlErrorAfter.setTimestamp(future);
        statusUtil.add(xmlErrorAfter);

        // Act & Assert: with a threshold of 'now' we expect a parsing error to be reported
        assertFalse("Expected XML parsing errors after the threshold", 
                    statusUtil.noXMLParsingErrorsOccurred(now));

        // 3) Add an older XML parsing error (should be ignored by the threshold)
        ErrorStatus xmlErrorBefore = new ErrorStatus("XML parsing error (old)", new Object());
        xmlErrorBefore.setTimestamp(past);
        statusUtil.add(xmlErrorBefore);

        // Act & Assert: with a threshold beyond all recorded timestamps, no XML errors should be reported
        long beyondAll = future + 1_000L;
        assertTrue("Expected no XML parsing errors after the latest timestamp", 
                   statusUtil.noXMLParsingErrorsOccurred(beyondAll));
    }
}
