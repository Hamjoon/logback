package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class BasicStatusManager_getLevel_4_STest {

    @Test
    public void testGetLevel() {
        // Create a new manager and verify the default level
        BasicStatusManager manager = new BasicStatusManager();
        assertEquals("Default level should be INFO", Status.INFO, manager.getLevel());

        // Change the level to ERROR and verify
        manager.setLevel(Status.ERROR);
        assertEquals("Level should be updated to ERROR", Status.ERROR, manager.getLevel());

        // Change the level to WARN and verify again
        manager.setLevel(Status.WARN);
        assertEquals("Level should be updated to WARN", Status.WARN, manager.getLevel());
    }
}
