package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.*;

public class StatusUtil_noXMLParsingErrorsOccurred_8_STest {

    @Test
    public void testNoXMLParsingErrorsOccurred() {
        // -----------------------------------------------------------------
        // Scenario 1: an XML parsing error with a level >= threshold is present
        // -----------------------------------------------------------------
        Context ctxWithError = Mockito.mock(Context.class);
        BasicStatusManager smWithError = new BasicStatusManager();
        // attach the manager to the mocked context
        Mockito.when(ctxWithError.getStatusManager()).thenReturn(smWithError);

        // add an ErrorStatus that contains the XML‑parsing text
        smWithError.add(new ErrorStatus("XML parsing error: unexpected token", null));

        StatusUtil utilWithError = new StatusUtil(ctxWithError);
        // Use the ERROR level as the threshold (Status.ERROR == 3 in Logback)
        boolean resultWithError = utilWithError.noXMLParsingErrorsOccurred(Status.ERROR);
        assertFalse("Expected false when an XML parsing error with level >= threshold exists", resultWithError);

        // -----------------------------------------------------------------
        // Scenario 2: no XML parsing errors (empty status list)
        // -----------------------------------------------------------------
        Context ctxWithoutError = Mockito.mock(Context.class);
        BasicStatusManager smWithoutError = new BasicStatusManager();
        Mockito.when(ctxWithoutError.getStatusManager()).thenReturn(smWithoutError);
        // No statuses are added – the list stays empty

        StatusUtil utilWithoutError = new StatusUtil(ctxWithoutError);
        boolean resultWithoutError = utilWithoutError.noXMLParsingErrorsOccurred(Status.ERROR);
        assertTrue("Expected true when no XML parsing errors are present", resultWithoutError);
    }
}
