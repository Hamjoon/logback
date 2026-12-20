package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_noXMLParsingErrorsOccurred_8_STest {

    @Test
    public void testNoXMLParsingErrorsOccurred() {
        // -----------------------------------------------------------------
        // Scenario 1: an XML parsing error with a level >= threshold is present
        // -----------------------------------------------------------------
        Context ctxWithError = Mockito.mock(Context.class);
        StatusManager smWithError = Mockito.mock(StatusManager.class);
        Mockito.when(ctxWithError.getStatusManager()).thenReturn(smWithError);

        List<Status> errorList = new ArrayList<>();
        // ErrorStatus has level ERROR (which is >= any reasonable threshold)
        errorList.add(new ErrorStatus("XML parsing error: unexpected token", null));
        Mockito.when(smWithError.getCopyOfStatusList()).thenReturn(errorList);

        StatusUtil utilWithError = new StatusUtil(ctxWithError);
        // Use the ERROR level as the threshold (Status.ERROR == 3 in Logback)
        boolean resultWithError = utilWithError.noXMLParsingErrorsOccurred(Status.ERROR);
        assertFalse("Expected false when an XML parsing error with level >= threshold exists", resultWithError);

        // -----------------------------------------------------------------
        // Scenario 2: no XML parsing errors (empty status list)
        // -----------------------------------------------------------------
        Context ctxWithoutError = Mockito.mock(Context.class);
        StatusManager smWithoutError = Mockito.mock(StatusManager.class);
        Mockito.when(ctxWithoutError.getStatusManager()).thenReturn(smWithoutError);
        Mockito.when(smWithoutError.getCopyOfStatusList()).thenReturn(Collections.emptyList());

        StatusUtil utilWithoutError = new StatusUtil(ctxWithoutError);
        boolean resultWithoutError = utilWithoutError.noXMLParsingErrorsOccurred(Status.ERROR);
        assertTrue("Expected true when no XML parsing errors are present", resultWithoutError);
    }
}
