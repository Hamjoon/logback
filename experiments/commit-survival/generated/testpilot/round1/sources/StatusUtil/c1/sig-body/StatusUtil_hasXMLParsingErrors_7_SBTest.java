package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_hasXMLParsingErrors_7_SBTest {

    @Test
    public void testHasXMLParsingErrors() {
        // --------- case 1: an XML parsing error is present -> should return true ----------
        Context ctxWithError = Mockito.mock(Context.class);
        StatusManager smWithError = Mockito.mock(StatusManager.class);
        List<Status> statusListWithError = new ArrayList<>();
        // create an ErrorStatus whose message contains the XML parsing constant
        statusListWithError.add(new ErrorStatus(CoreConstants.XML_PARSING, this));
        Mockito.when(smWithError.getCopyOfStatusList()).thenReturn(statusListWithError);
        Mockito.when(ctxWithError.getStatusManager()).thenReturn(smWithError);

        StatusUtil utilWithError = new StatusUtil(ctxWithError);
        assertTrue("Expected XML parsing error to be detected", utilWithError.hasXMLParsingErrors(0L));

        // --------- case 2: no XML parsing error present -> should return false ----------
        Context ctxWithoutError = Mockito.mock(Context.class);
        StatusManager smWithoutError = Mockito.mock(StatusManager.class);
        List<Status> emptyStatusList = new ArrayList<>();
        Mockito.when(smWithoutError.getCopyOfStatusList()).thenReturn(emptyStatusList);
        Mockito.when(ctxWithoutError.getStatusManager()).thenReturn(smWithoutError);

        StatusUtil utilWithoutError = new StatusUtil(ctxWithoutError);
        assertFalse("Expected no XML parsing error to be detected", utilWithoutError.hasXMLParsingErrors(0L));
    }
}
