package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class BasicStatusManager_getLevel_4_STest {

    @Test
    public void testGetLevel() {
        BasicStatusManager manager = new BasicStatusManager();

        // Verify the default level (logback uses INFO as the default)
        assertEquals("Default level should be INFO", Status.INFO, manager.getLevel());

        // Change the level to WARN and verify
        manager.setLevel(Status.WARN);
        assertEquals("Level should be updated to WARN", Status.WARN, manager.getLevel());

        // Change the level to DEBUG and verify
        manager.setLevel(Status.DEBUG);
        assertEquals("Level should be updated to DEBUG", Status.DEBUG, manager.getLevel());

        // Change the level to ERROR and verify
        manager.setLevel(Status.ERROR);
        assertEquals("Level should be updated to ERROR", Status.ERROR, manager.getLevel());
    }
}
