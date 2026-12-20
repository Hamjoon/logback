package ch.qos.logback.core;

import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class BasicStatusManager_getLevel_4_STest {

    @Test
    public void testGetLevel() {
        BasicStatusManager manager = new BasicStatusManager();

        // Verify the default level (logback defines it as Status.ERROR)
        assertEquals(Status.ERROR, manager.getLevel());

        // Change the level to INFO and verify
        manager.setLevel(Status.INFO);
        assertEquals(Status.INFO, manager.getLevel());

        // Change the level to WARN and verify
        manager.setLevel(Status.WARN);
        assertEquals(Status.WARN, manager.getLevel());
    }
}
