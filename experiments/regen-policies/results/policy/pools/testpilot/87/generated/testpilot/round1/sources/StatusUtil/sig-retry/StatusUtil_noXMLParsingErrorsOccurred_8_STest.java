package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_noXMLParsingErrorsOccurred_8_STest {

    @Test
    public void testNoXMLParsingErrorsOccurred() {
        // ---------- case 1: an XML parsing error after the threshold -> should return false ----------
        // mock Context and StatusManager
        Context ctxWithError = Mockito.mock(Context.class);
        StatusManager smWithError = Mockito.mock(StatusManager.class);
        Mockito.when(ctxWithError.getStatusManager()).thenReturn(smWithError);

        // create a status list that contains an XML parsing error
        List<Status> errorList = new ArrayList<>();
        long threshold = System.currentTimeMillis() - 10; // a moment in the past
        // the Status constructor records the current time, which will be after the threshold
        Status xmlParsingError = new ErrorStatus("XML parsing error", this);
        errorList.add(xmlParsingError);
        Mockito.when(smWithError.getCopyOfStatusList()).thenReturn(errorList);

        // instantiate StatusUtil with the mocked context
        StatusUtil utilWithError = new StatusUtil(ctxWithError);

        // the method must detect the XML parsing error and return false
        assertFalse(utilWithError.noXMLParsingErrorsOccurred(threshold));

        // ---------- case 2: no XML parsing error after the threshold -> should return true ----------
        Context ctxWithoutError = Mockito.mock(Context.class);
        StatusManager smWithoutError = Mockito.mock(StatusManager.class);
        Mockito.when(ctxWithoutError.getStatusManager()).thenReturn(smWithoutError);

        // create a status list that does NOT contain an XML parsing error
        List<Status> okList = new ArrayList<>();
        // a non‑XML related INFO status
        Status infoStatus = new InfoStatus("All good", this);
        okList.add(infoStatus);
        Mockito.when(smWithoutError.getCopyOfStatusList()).thenReturn(okList);

        // instantiate StatusUtil with the mocked context
        StatusUtil utilWithoutError = new StatusUtil(ctxWithoutError);

        // now the method should report no XML parsing errors
        assertTrue(utilWithoutError.noXMLParsingErrorsOccurred(threshold));
    }
}
