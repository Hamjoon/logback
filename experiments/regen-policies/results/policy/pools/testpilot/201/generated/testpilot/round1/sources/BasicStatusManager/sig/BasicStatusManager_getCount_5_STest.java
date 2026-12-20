package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class BasicStatusManager_getCount_5_STest {

    @Test
    public void testGetCount() {
        // Create a fresh manager; count should start at 0
        BasicStatusManager statusManager = new BasicStatusManager();
        assertEquals("Initial count should be zero", 0, statusManager.getCount());

        // Add a first status and verify count increments to 1
        statusManager.add(new InfoStatus("first message", this));
        assertEquals("Count after one addition", 1, statusManager.getCount());

        // Add two more statuses
        statusManager.add(new InfoStatus("second message", this));
        statusManager.add(new InfoStatus("third message", null)); // origin can be null

        // Verify the total count reflects all three additions
        assertEquals("Count after three additions", 3, statusManager.getCount());
    }
}
