package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusUtil#isWarningOrErrorFree(long)}.
 */
public class StatusUtil_isWarningOrErrorFree_11_STest {

    @Test
    public void testIsWarningOrErrorFree() {
        // Arrange: mock a Context that returns a fresh BasicStatusManager
        Context mockContext = Mockito.mock(Context.class);
        BasicStatusManager statusManager = new BasicStatusManager();
        Mockito.when(mockContext.getStatusManager()).thenReturn(statusManager);

        // Create the StatusUtil instance under test
        StatusUtil util = new StatusUtil(mockContext);

        // Use a threshold that includes all timestamps (0 = epoch)
        long threshold = 0L;

        // 1) No warning or error present → should be true
        assertTrue("Expected no warnings or errors to be reported", util.isWarningOrErrorFree(threshold));

        // 2) Add a warning status → should be false
        statusManager.add(new WarnStatus("a warning", null));
        assertFalse("Expected warning to be detected", util.isWarningOrErrorFree(threshold));

        // 3) Add an error status (in addition to the warning) → should still be false
        statusManager.add(new ErrorStatus("an error", null));
        assertFalse("Expected error to be detected", util.isWarningOrErrorFree(threshold));
    }
}
