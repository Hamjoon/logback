package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusUtil#noXMLParsingErrorsOccurred(long)}.
 */
public class StatusUtil_noXMLParsingErrorsOccurred_8_SBTest {

    @Test
    public void testNoXMLParsingErrorsOccurred() {
        // Arrange: create a mock Context and a real StatusManager
        Context mockContext = Mockito.mock(Context.class);
        BasicStatusManager statusManager = new BasicStatusManager();
        Mockito.when(mockContext.getStatusManager()).thenReturn(statusManager);
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // A timestamp well before any status will be added
        long pastThreshold = System.currentTimeMillis() - 1000L;

        // Initially there are no statuses, so the method must return true
        assertTrue("No XML parsing errors should be reported before any status is added",
                statusUtil.noXMLParsingErrorsOccurred(pastThreshold));

        // Act: add an XML‑parsing related error status (date is set to now)
        ErrorStatus xmlError = new ErrorStatus(
                "XML parsing error while loading configuration", mockContext);
        statusManager.add(xmlError);

        // The same past threshold now sees an error that occurred after it
        assertFalse("An XML parsing error after the threshold should cause the method to return false",
                statusUtil.noXMLParsingErrorsOccurred(pastThreshold));

        // A threshold after the error's timestamp should again yield true
        long futureThreshold = System.currentTimeMillis() + 1000L;
        assertTrue("When the threshold is after the error timestamp, no recent XML parsing errors occurred",
                statusUtil.noXMLParsingErrorsOccurred(futureThreshold));
    }
}
