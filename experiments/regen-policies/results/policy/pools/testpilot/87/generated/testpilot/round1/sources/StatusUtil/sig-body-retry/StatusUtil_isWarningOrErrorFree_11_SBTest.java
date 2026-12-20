package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_isWarningOrErrorFree_11_SBTest {

    @Test
    public void testIsWarningOrErrorFree() {
        // Arrange – a fresh context and StatusUtil
        ContextBase context = new ContextBase();
        StatusUtil statusUtil = new StatusUtil(context);

        // No status added yet → should be warning‑or‑error free
        assertTrue("Expected true when no statuses are present", statusUtil.isWarningOrErrorFree(0L));

        // Add an INFO status – still warning‑or‑error free
        context.getStatusManager().add(new InfoStatus("just an info", this));
        assertTrue("Expected true when only INFO statuses are present", statusUtil.isWarningOrErrorFree(0L));

        // Add a WARN status – now it is *not* warning‑or‑error free
        context.getStatusManager().add(new WarnStatus("a warning", this));
        assertFalse("Expected false when a WARN status is present", statusUtil.isWarningOrErrorFree(0L));

        // Verify that a threshold that excludes the WARN status restores the true condition
        long futureThreshold = System.currentTimeMillis() + 1000; // after all current timestamps
        assertTrue("Expected true when threshold excludes existing WARN status", statusUtil.isWarningOrErrorFree(futureThreshold));
    }
}
