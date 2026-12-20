package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_isErrorFree_10_SBTest {

    @Test
    public void testIsErrorFree() {
        // Set up a Context with a BasicStatusManager
        ContextBase context = new ContextBase();
        BasicStatusManager statusManager = new BasicStatusManager();
        context.setStatusManager(statusManager);
        StatusUtil statusUtil = new StatusUtil(context);

        // Capture a threshold timestamp before any status is added
        long threshold = System.currentTimeMillis();

        // No status added yet → should be error‑free
        assertTrue("Should be error‑free when no status exists", statusUtil.isErrorFree(threshold));

        // Add an INFO status after the threshold
        statusManager.add(new InfoStatus("just an info", this));
        assertTrue("INFO status must not break error‑free guarantee", statusUtil.isErrorFree(threshold));

        // Add an ERROR status after the threshold
        statusManager.add(new ErrorStatus("something went wrong", this));
        assertFalse("Presence of an ERROR status must make isErrorFree return false", statusUtil.isErrorFree(threshold));

        // Use a later threshold that is after the ERROR status timestamp
        long laterThreshold = System.currentTimeMillis();
        assertTrue("A threshold after the ERROR status should be considered error‑free", statusUtil.isErrorFree(laterThreshold));
    }
}
