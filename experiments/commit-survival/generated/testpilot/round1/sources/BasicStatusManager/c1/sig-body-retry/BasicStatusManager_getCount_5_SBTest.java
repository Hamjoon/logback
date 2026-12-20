package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import static org.junit.Assert.*;

public class BasicStatusManager_getCount_5_SBTest {

    @Test
    public void testGetCount() {
        // Arrange: create a fresh manager
        BasicStatusManager manager = new BasicStatusManager();

        // Initially the count should be zero
        assertEquals("Initial count should be 0", 0, manager.getCount());

        // Act & Assert: add a first status and verify the count increments
        Status first = new ErrorStatus("first message", this);
        manager.add(first);
        assertEquals("Count after adding one status should be 1", 1, manager.getCount());

        // Add a second status
        Status second = new WarnStatus("second message", this);
        manager.add(second);
        assertEquals("Count after adding two statuses should be 2", 2, manager.getCount());

        // Add a third status
        Status third = new InfoStatus("third message", this);
        manager.add(third);
        assertEquals("Count after adding three statuses should be 3", 3, manager.getCount());
    }
}
