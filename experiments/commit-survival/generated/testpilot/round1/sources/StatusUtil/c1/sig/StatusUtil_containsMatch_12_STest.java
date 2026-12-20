package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_containsMatch_12_STest {

    @Test
    public void testContainsMatch() {
        // create a fresh context and obtain its StatusManager
        Context context = new ContextBase();
        StatusManager sm = context.getStatusManager();

        // add a couple of Status objects with different levels and messages
        sm.add(new Status(Status.WARN, "Test error occurred"));
        sm.add(new Status(Status.INFO, "All is fine"));

        // 1) Matching level (WARN) and a regex that matches the message -> should be true
        assertTrue(StatusUtil.containsMatch(sm, 0L, Status.WARN, "error"));

        // 2) Matching regex but a level that does not exist among the added statuses -> should be false
        assertFalse(StatusUtil.containsMatch(sm, 0L, Status.ERROR, "error"));

        // 3) Matching level but a regex that does not match any message -> should be false
        assertFalse(StatusUtil.containsMatch(sm, 0L, Status.WARN, "nomatch"));
    }
}
