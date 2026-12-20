package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class BasicStatusManager_getCount_5_STest {

    @Test
    public void testGetCount() {
        // Create a fresh manager and verify the initial count is zero
        BasicStatusManager manager = new BasicStatusManager();
        assertEquals("Initial count should be 0", 0, manager.getCount());

        // Add a first status and verify the count increments to 1
        manager.add(new InfoStatus("first status", this));
        assertEquals("Count after adding one status should be 1", 1, manager.getCount());

        // Add two more statuses
        manager.add(new InfoStatus("second status", this));
        manager.add(new InfoStatus("third status", this));

        // Verify the count reflects all three added statuses
        assertEquals("Count after adding three statuses should be 3", 3, manager.getCount());
    }
}
