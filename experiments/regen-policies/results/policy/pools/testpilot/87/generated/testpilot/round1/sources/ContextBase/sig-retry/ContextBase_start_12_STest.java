package ch.qos.logback.core;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class ContextBase_start_12_STest {

    @Test
    public void testStart() {
        // create a fresh context
        ContextBase context = new ContextBase();

        // initially the context must not be started
        assertFalse("Context should not be started before start() is called", context.isStarted());

        // first start – should initialise the context
        context.start();

        // the context must now report as started
        assertTrue("Context should be started after start()", context.isStarted());

        // verify that an InfoStatus about the start is present in the status manager
        StatusManager statusManager = context.getStatusManager();
        assertNotNull("StatusManager should be non‑null after start()", statusManager);
        List<Status> statusList = statusManager.getCopyOfStatusList();
        boolean foundInfo = false;
        for (Status s : statusList) {
            if (s instanceof InfoStatus && s.getMessage().contains("Context started")) {
                foundInfo = true;
                break;
            }
        }
        assertTrue("An InfoStatus indicating the context started should be present", foundInfo);

        // second start – should be idempotent and not throw an exception
        context.start();
        // still started
        assertTrue("Context should remain started after a second start()", context.isStarted());
    }
}
