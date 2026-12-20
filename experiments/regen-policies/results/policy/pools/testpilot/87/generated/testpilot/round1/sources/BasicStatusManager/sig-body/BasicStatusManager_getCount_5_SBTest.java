package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class BasicStatusManager_getCount_5_SBTest {

    @Test
    public void testGetCount() {
        // Create a fresh manager – count should start at 0
        BasicStatusManager manager = new BasicStatusManager();
        assertEquals("Initial count should be zero", 0, manager.getCount());

        // Add first status and verify count increments to 1
        Status first = new InfoStatus("first message", this);
        manager.add(first);
        assertEquals("Count after adding one status", 1, manager.getCount());

        // Add second status and verify count increments to 2
        Status second = new WarnStatus("second message", this);
        manager.add(second);
        assertEquals("Count after adding two statuses", 2, manager.getCount());
    }
}
