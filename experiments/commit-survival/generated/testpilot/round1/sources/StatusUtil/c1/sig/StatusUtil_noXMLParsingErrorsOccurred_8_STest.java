package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusUtil#noXMLParsingErrorsOccurred(long)}.
 */
public class StatusUtil_noXMLParsingErrorsOccurred_8_STest {

    @Test
    public void testNoXMLParsingErrorsOccurred() {
        // Arrange: create a mock Context and a real BasicStatusManager
        Context context = Mockito.mock(Context.class);
        BasicStatusManager statusManager = new BasicStatusManager();
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // Add an XML‑parsing error status (timestamp is set at construction time)
        ErrorStatus xmlError = new ErrorStatus("XML parsing error", this);
        statusManager.add(xmlError);

        // Create the StatusUtil instance under test
        StatusUtil util = new StatusUtil(context);

        // Act & Assert:
        // 1. Use a threshold that is *after* the error timestamp – no errors should be reported.
        long thresholdAfterError = System.currentTimeMillis() + 1000L;
        assertTrue("Expected no XML parsing errors after the threshold", util.noXMLParsingErrorsOccurred(thresholdAfterError));

        // 2. Use a threshold that is *before* the error timestamp – the error should be detected.
        long thresholdBeforeError = System.currentTimeMillis() - 1000L;
        assertFalse("Expected XML parsing errors before the threshold", util.noXMLParsingErrorsOccurred(thresholdBeforeError));
    }
}
