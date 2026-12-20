package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link StatusUtil#hasXMLParsingErrors(long)}.
 */
public class StatusUtil_hasXMLParsingErrors_7_SBTest {

    @Test
    public void testHasXMLParsingErrors() {
        // ----- Setup common mocks -----
        // Mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ----- Case 1: XML parsing error present -----
        // Create a mock Status that represents an ERROR with XML parsing message
        Status xmlErrorStatus = Mockito.mock(Status.class);
        Mockito.when(xmlErrorStatus.getLevel()).thenReturn(Status.ERROR);
        Mockito.when(xmlErrorStatus.getMessage())
               .thenReturn("Failed to parse XML: " + CoreConstants.XML_PARSING);
        // Ensure the timestamp is *after* the threshold we will pass (0L)
        Mockito.when(xmlErrorStatus.getTimestamp()).thenReturn(1L);
        List<Status> errorList = new ArrayList<>();
        errorList.add(xmlErrorStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(errorList);

        // Instantiate StatusUtil with the mocked context
        StatusUtil utilWithError = new StatusUtil(mockContext);

        // Threshold 0 should capture any error that occurred after time 0
        assertTrue("Expected XML parsing error to be detected", utilWithError.hasXMLParsingErrors(0L));

        // ----- Case 2: No XML parsing error -----
        // Create a mock Status that is an ERROR but without the XML parsing fragment
        Status nonXmlErrorStatus = Mockito.mock(Status.class);
        Mockito.when(nonXmlErrorStatus.getLevel()).thenReturn(Status.ERROR);
        Mockito.when(nonXmlErrorStatus.getMessage()).thenReturn("Some other error");
        // Also give it a timestamp after the threshold
        Mockito.when(nonXmlErrorStatus.getTimestamp()).thenReturn(1L);
        List<Status> nonErrorList = Collections.singletonList(nonXmlErrorStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(nonErrorList);

        // New instance (or reuse) – the internal call will fetch the updated list
        StatusUtil utilWithoutError = new StatusUtil(mockContext);

        // Should return false because no status contains the XML parsing marker
        assertFalse("Did not expect XML parsing error to be detected", utilWithoutError.hasXMLParsingErrors(0L));
    }
}
