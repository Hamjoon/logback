package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_hasXMLParsingErrors_7_SBTest {

    @Test
    public void testHasXMLParsingErrors() {
        // Arrange – create a mock Context and StatusManager that returns a single ERROR status
        // containing the XML parsing marker.
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a real ErrorStatus instance (level ERROR) with a message that includes the XML parsing token.
        // ErrorStatus constructor: ErrorStatus(String msg, Object origin)
        Status errorStatus = new ErrorStatus(
                CoreConstants.XML_PARSING + " – malformed element",
                "testOrigin"
        );
        List<Status> statusList = Collections.singletonList(errorStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Create the utility under test.
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Act & Assert – a threshold before the status timestamp should detect the error.
        assertTrue("Expected XML parsing error to be detected with old threshold",
                statusUtil.hasXMLParsingErrors(0L));

        // Act & Assert – a threshold after the status timestamp should not detect the error.
        long futureThreshold = System.currentTimeMillis() + 10_000L;
        assertFalse("Did not expect XML parsing error to be detected with future threshold",
                statusUtil.hasXMLParsingErrors(futureThreshold));
    }
}
