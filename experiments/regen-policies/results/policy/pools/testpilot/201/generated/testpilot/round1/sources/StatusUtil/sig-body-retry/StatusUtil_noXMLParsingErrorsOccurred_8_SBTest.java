package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_noXMLParsingErrorsOccurred_8_SBTest {

    @Test
    public void testNoXMLParsingErrorsOccurred() {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // Create a status that represents an XML parsing error
        ErrorStatus xmlError = new ErrorStatus("XML parsing error", this, null);
        // Create another error that does NOT contain "XML" in its message
        ErrorStatus otherError = new ErrorStatus("Some other error", this, null);

        // The list returned by the StatusManager will contain both statuses
        List<Status> statusList = Arrays.asList(xmlError, otherError);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Initialise the StatusUtil with the mocked Context (use the appropriate constructor)
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Capture the timestamp of the created statuses (they are set at construction time)
        long errorTimestamp = xmlError.getDate();

        // ----- Act & Assert ---------------------------------------------------
        // 1. Threshold *before* the error timestamps → an XML parsing error is present
        long pastThreshold = errorTimestamp - 1000L;
        assertFalse(
                "Expected XML parsing errors to be reported when threshold is before the error timestamp",
                statusUtil.noXMLParsingErrorsOccurred(pastThreshold)
        );

        // 2. Threshold *after* the error timestamps → no XML parsing errors should be reported
        long futureThreshold = errorTimestamp + 1000L;
        assertTrue(
                "Expected no XML parsing errors when threshold is after the error timestamp",
                statusUtil.noXMLParsingErrorsOccurred(futureThreshold)
        );
    }
}
