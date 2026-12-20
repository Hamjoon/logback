package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusUtil_hasXMLParsingErrors_7_STest {

    @Test
    public void testHasXMLParsingErrors() {
        // ---------- scenario 1 : an XML parsing error is present ----------
        // mock the Context and its StatusManager
        Context ctxWithError = mock(Context.class);
        StatusManager mgrWithError = mock(StatusManager.class);
        when(ctxWithError.getStatusManager()).thenReturn(mgrWithError);

        // create a Status that mimics an XML parsing error
        Status xmlErrorStatus = new ErrorStatus("XML parsing error: invalid element", null);
        List<Status> errorList = new ArrayList<>();
        errorList.add(xmlErrorStatus);
        when(mgrWithError.getCopyOfStatusList()).thenReturn(errorList);

        // instantiate the util and invoke the method
        StatusUtil utilWithError = new StatusUtil(ctxWithError);
        // use a threshold of 0 so that any timestamp qualifies
        boolean hasError = utilWithError.hasXMLParsingErrors(0L);
        assertTrue("Expected XML parsing error to be detected", hasError);

        // ---------- scenario 2 : no XML parsing errors ----------
        Context ctxWithoutError = mock(Context.class);
        StatusManager mgrWithoutError = mock(StatusManager.class);
        when(ctxWithoutError.getStatusManager()).thenReturn(mgrWithoutError);
        when(mgrWithoutError.getCopyOfStatusList()).thenReturn(Collections.emptyList());

        StatusUtil utilWithoutError = new StatusUtil(ctxWithoutError);
        boolean hasNoError = utilWithoutError.hasXMLParsingErrors(0L);
        assertFalse("Expected no XML parsing errors to be reported", hasNoError);
    }
}
