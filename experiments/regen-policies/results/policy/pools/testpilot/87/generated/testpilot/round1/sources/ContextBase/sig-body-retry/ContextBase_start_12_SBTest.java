package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;

public class ContextBase_start_12_SBTest {

    @Test
    public void testStart() {
        // Arrange – create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Pre‑condition checks
        assertFalse("Context should not be started initially", context.isStarted());

        StatusManager statusManager = context.getStatusManager();
        assertNotNull("StatusManager must be non‑null", statusManager);
        int statusCountBefore = statusManager.getCopyOfStatusList().size();

        // Act – start the context
        context.start();

        // Assert – the started flag is set
        assertTrue("Context should be marked as started after start()", context.isStarted());

        // Assert – at least the same number of status entries are present after start()
        int statusCountAfter = statusManager.getCopyOfStatusList().size();
        assertTrue("Status list size should not shrink after start()", statusCountAfter >= statusCountBefore);

        // If a new status entry was added, verify that it is an InfoStatus with the expected message
        if (statusCountAfter > statusCountBefore) {
            Status lastStatus = statusManager.getCopyOfStatusList().get(statusCountAfter - 1);
            assertTrue("The last status should be an InfoStatus", lastStatus instanceof InfoStatus);
            assertEquals("Context started", ((InfoStatus) lastStatus).getMessage());
        }

        // Act – call start() again (should be idempotent)
        context.start();

        // Assert – no additional status entries are added and the started flag stays true
        int statusCountAfterSecondStart = statusManager.getCopyOfStatusList().size();
        assertEquals("Calling start() a second time must not add another status",
                     statusCountAfter, statusCountAfterSecondStart);
        assertTrue("Context must remain started after a second start()", context.isStarted());
    }
}
