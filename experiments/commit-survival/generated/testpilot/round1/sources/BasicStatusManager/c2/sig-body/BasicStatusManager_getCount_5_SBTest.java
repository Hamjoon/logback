package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class BasicStatusManager_getCount_5_SBTest {

    @Test
    public void testGetCount() {
        // Create a fresh manager and verify the initial count is zero
        BasicStatusManager manager = new BasicStatusManager();
        assertEquals("Initial count should be 0", 0, manager.getCount());

        // Add a first status and verify the count increments to 1
        Status first = new InfoStatus("first message", this);
        manager.add(first);
        assertEquals("Count after adding one status should be 1", 1, manager.getCount());

        // Add a second status and verify the count increments to 2
        Status second = new InfoStatus("second message", this);
        manager.add(second);
        assertEquals("Count after adding two statuses should be 2", 2, manager.getCount());
    }
}
