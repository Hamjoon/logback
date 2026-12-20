package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_isWarningOrErrorFree_11_SBTest {

    @Test
    public void testIsWarningOrErrorFree() {
        // Arrange: create a context and a StatusUtil instance
        ContextBase context = new ContextBase();
        StatusUtil statusUtil = new StatusUtil(context);

        // Act & Assert: with only an INFO status the method should return true
        context.getStatusManager().add(new InfoStatus("just info", this));
        assertTrue("Expected warning‑or‑error‑free when only INFO is present",
                statusUtil.isWarningOrErrorFree(0L));

        // Add a WARN status – now the method must return false
        context.getStatusManager().add(new WarnStatus("a warning", this));
        assertFalse("Expected not warning‑or‑error‑free when WARN is present",
                statusUtil.isWarningOrErrorFree(0L));

        // Add an ERROR status – still false (once a warning/error exists it stays false)
        context.getStatusManager().add(new ErrorStatus("an error", this));
        assertFalse("Expected not warning‑or‑error‑free when ERROR is present",
                statusUtil.isWarningOrErrorFree(0L));
    }
}
