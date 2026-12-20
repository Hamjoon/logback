package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import org.mockito.Mockito;

public class StatusUtil_hasXMLParsingErrors_7_STest {

    @Test
    public void testHasXMLParsingErrors() {
        // ---------- scenario 1 : an XML parsing error is present ----------
        // mock Context and its StatusManager
        Context ctxWithError = Mockito.mock(Context.class);
        StatusManager smWithError = Mockito.mock(StatusManager.class);
        Mockito.when(ctxWithError.getStatusManager()).thenReturn(smWithError);

        // create a list containing an ErrorStatus whose message mentions XML
        List<Status> errorList = new ArrayList<>();
        ErrorStatus xmlError = new ErrorStatus("XML parsing error: unexpected token", null);
        errorList.add(xmlError);
        Mockito.when(smWithError.getCopyOfStatusList()).thenReturn(errorList);

        // instantiate the util and verify it detects the XML error
        StatusUtil utilWithError = new StatusUtil(ctxWithError);
        assertTrue("Expected XML parsing error to be detected", utilWithError.hasXMLParsingErrors(0L));

        // ---------- scenario 2 : no XML parsing errors ----------
        Context ctxWithoutError = Mockito.mock(Context.class);
        StatusManager smWithoutError = Mockito.mock(StatusManager.class);
        Mockito.when(ctxWithoutError.getStatusManager()).thenReturn(smWithoutError);
        Mockito.when(smWithoutError.getCopyOfStatusList()).thenReturn(Collections.emptyList());

        StatusUtil utilWithoutError = new StatusUtil(ctxWithoutError);
        assertFalse("Expected no XML parsing errors to be reported", utilWithoutError.hasXMLParsingErrors(0L));
    }
}
