package ch.qos.logback.core;

import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class BasicStatusManager_getLevel_4_SBTest {

    @Test
    public void testGetLevel() {
        // instantiate the manager
        BasicStatusManager manager = new BasicStatusManager();

        // 1. Verify the default level (logback defines it as ERROR)
        assertEquals("Default level should be ERROR", Status.ERROR, manager.getLevel());

        // 2. Change the level to WARN and verify
        manager.setLevel(Status.WARN);
        assertEquals("Level after setting to WARN", Status.WARN, manager.getLevel());

        // 3. Change the level to INFO and verify
        manager.setLevel(Status.INFO);
        assertEquals("Level after setting to INFO", Status.INFO, manager.getLevel());
    }
}
