package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_hasXMLParsingErrors_7_STest {

    @Test
    public void testHasXMLParsingErrors() {
        // ------------------------------------------------------------
        // Arrange – mock the Logback context and its StatusManager
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ------------------------------------------------------------
        // Create a status that represents an XML parsing error
        // ------------------------------------------------------------
        ErrorStatus xmlError = new ErrorStatus("XML parsing error", this);
        long xmlErrorTimestamp = xmlError.getDate(); // timestamp assigned at construction

        // ------------------------------------------------------------
        // Create another error that is NOT related to XML parsing
        // ------------------------------------------------------------
        ErrorStatus otherError = new ErrorStatus("Some other error", this);
        long otherErrorTimestamp = otherError.getDate();

        // ------------------------------------------------------------
        // First scenario – list contains an XML parsing error
        // ------------------------------------------------------------
        List<Status> statusListWithXml = Arrays.asList(xmlError, otherError);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusListWithXml);

        StatusUtil util = new StatusUtil(mockContext);

        // Threshold older than the error timestamp → should detect the XML error
        assertTrue("XML parsing error should be reported when threshold is older",
                util.hasXMLParsingErrors(xmlErrorTimestamp - 1_000));

        // Threshold newer than the error timestamp → should NOT report the XML error
        assertFalse("XML parsing error should NOT be reported when threshold is newer",
                util.hasXMLParsingErrors(xmlErrorTimestamp + 1_000));

        // ------------------------------------------------------------
        // Second scenario – list does NOT contain any XML parsing error
        // ------------------------------------------------------------
        List<Status> statusListWithoutXml = Collections.singletonList(otherError);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusListWithoutXml);

        // Even with an old threshold, no XML error exists → should return false
        assertFalse("Should return false when no XML parsing errors are present",
                util.hasXMLParsingErrors(otherErrorTimestamp - 1_000));
    }
}
