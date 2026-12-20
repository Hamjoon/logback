package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class BasicStatusManager_getCount_5_SBTest {

    @Test
    public void testGetCount() {
        // Arrange: create a fresh manager
        BasicStatusManager manager = new BasicStatusManager();

        // Initially the count should be zero
        assertEquals("Initial count should be 0", 0, manager.getCount());

        // Act: add a first status
        manager.add(new InfoStatus("first status", this));

        // Assert: count should be 1
        assertEquals("Count after adding one status should be 1", 1, manager.getCount());

        // Act: add a second status
        manager.add(new InfoStatus("second status", this));

        // Assert: count should be 2
        assertEquals("Count after adding two statuses should be 2", 2, manager.getCount());
    }
}
