package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link StatusUtil#hasXMLParsingErrors(long)}.
 */
public class StatusUtil_hasXMLParsingErrors_7_STest {

    @Test
    public void testHasXMLParsingErrors() {
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a status that represents an XML parsing error
        ErrorStatus xmlError = new ErrorStatus("XML parsing error", this);
        // Create another error status that does NOT contain "XML" in its message
        ErrorStatus otherError = new ErrorStatus("Some other error", this);

        // Use the timestamps that Logback assigns automatically
        long xmlErrorTimestamp = xmlError.getDate();

        // Assemble the status list returned by the mocked StatusManager
        List<Status> statusList = new ArrayList<>();
        statusList.add(xmlError);
        statusList.add(otherError);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Instantiate the utility under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // 1. Threshold before the error timestamp → should detect the XML error
        assertTrue(
                "XML parsing error should be reported when threshold is before the error timestamp",
                statusUtil.hasXMLParsingErrors(xmlErrorTimestamp - 1000)
        );

        // 2. Threshold after the error timestamp → should NOT report the XML error
        assertFalse(
                "XML parsing error should NOT be reported when threshold is after the error timestamp",
                statusUtil.hasXMLParsingErrors(xmlErrorTimestamp + 1000)
        );
    }
}
