package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_hasXMLParsingErrors_7_SBTest {

    @Test
    public void testHasXMLParsingErrors() {
        // ----- arrange: context with a status manager that reports an XML parsing error -----
        Context ctxWithXmlError = Mockito.mock(Context.class);
        StatusManager smWithXmlError = Mockito.mock(StatusManager.class);
        Mockito.when(ctxWithXmlError.getStatusManager()).thenReturn(smWithXmlError);

        // create an ERROR status whose message contains the XML parsing marker
        ErrorStatus xmlError = new ErrorStatus(CoreConstants.XML_PARSING + " failed", this);
        // add a non‑XML error to ensure the method really filters by the message
        ErrorStatus otherError = new ErrorStatus("some other error", this);

        List<Status> statusListWithXml = new ArrayList<>();
        statusListWithXml.add(xmlError);
        statusListWithXml.add(otherError);
        Mockito.when(smWithXmlError.getCopyOfStatusList()).thenReturn(statusListWithXml);

        StatusUtil utilWithXml = new StatusUtil(ctxWithXmlError);

        // threshold 0 guarantees that the timestamps of the created statuses are > threshold
        assertTrue("Should detect XML parsing errors when present", utilWithXml.hasXMLParsingErrors(0L));

        // ----- arrange: context with a status manager that reports no XML parsing error -----
        Context ctxWithoutXmlError = Mockito.mock(Context.class);
        StatusManager smWithoutXmlError = Mockito.mock(StatusManager.class);
        Mockito.when(ctxWithoutXmlError.getStatusManager()).thenReturn(smWithoutXmlError);

        // only a non‑XML error
        List<Status> statusListWithoutXml = new ArrayList<>();
        statusListWithoutXml.add(otherError);
        Mockito.when(smWithoutXmlError.getCopyOfStatusList()).thenReturn(statusListWithoutXml);

        StatusUtil utilWithoutXml = new StatusUtil(ctxWithoutXmlError);

        // should return false because no status message contains the XML parsing marker
        assertFalse("Should not detect XML parsing errors when none are present", utilWithoutXml.hasXMLParsingErrors(0L));
    }
}
