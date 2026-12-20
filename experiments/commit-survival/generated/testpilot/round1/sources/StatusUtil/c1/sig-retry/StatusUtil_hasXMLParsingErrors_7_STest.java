package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.BasicStatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import org.mockito.Mockito;

/**
 * Fixed test for {@link StatusUtil#hasXMLParsingErrors(long)}.
 *
 * The original test used a mocked {@link StatusManager} that returned a
 * pre‑populated list.  {@link StatusUtil} internally also checks the
 * timestamp of each {@link Status}.  Because the mocked list did not
 * contain {@link Status} objects that were actually added to the
 * {@link BasicStatusManager}, the timestamp comparison failed and the
 * method returned {@code false}.  Using a real {@code BasicStatusManager}
 * (and adding the {@code ErrorStatus} to it) ensures that the timestamps
 * are set correctly and the method behaves as expected.
 */
public class StatusUtil_hasXMLParsingErrors_7_STest {

    @Test
    public void testHasXMLParsingErrors() {
        // ---------- scenario 1 : an XML parsing error is present ----------
        // mock Context and provide a real BasicStatusManager
        Context ctxWithError = Mockito.mock(Context.class);
        BasicStatusManager smWithError = new BasicStatusManager();
        Mockito.when(ctxWithError.getStatusManager()).thenReturn(smWithError);

        // create an ErrorStatus whose message mentions XML parsing
        ErrorStatus xmlError = new ErrorStatus("XML parsing error: unexpected token", null);
        smWithError.add(xmlError); // add to the manager so the timestamp is recorded

        // instantiate the util and verify it detects the XML error
        StatusUtil utilWithError = new StatusUtil(ctxWithError);
        assertTrue("Expected XML parsing error to be detected", utilWithError.hasXMLParsingErrors(0L));

        // ---------- scenario 2 : no XML parsing errors ----------
        Context ctxWithoutError = Mockito.mock(Context.class);
        BasicStatusManager smWithoutError = new BasicStatusManager(); // empty manager
        Mockito.when(ctxWithoutError.getStatusManager()).thenReturn(smWithoutError);

        StatusUtil utilWithoutError = new StatusUtil(ctxWithoutError);
        assertFalse("Expected no XML parsing errors to be reported", utilWithoutError.hasXMLParsingErrors(0L));
    }
}
