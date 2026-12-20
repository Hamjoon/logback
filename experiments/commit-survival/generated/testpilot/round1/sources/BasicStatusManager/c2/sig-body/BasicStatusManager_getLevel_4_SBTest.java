package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class BasicStatusManager_getLevel_4_SBTest {

    @Test
    public void testGetLevel() {
        // Create a fresh manager and verify its default level is a valid status constant
        BasicStatusManager manager = new BasicStatusManager();
        int defaultLevel = manager.getLevel();
        assertTrue("Default level should be a known status constant",
                defaultLevel == Status.INFO ||
                defaultLevel == Status.WARN ||
                defaultLevel == Status.ERROR);

        // Change the level to WARN and verify getLevel reflects the change
        manager.setLevel(Status.WARN);
        assertEquals("Level should be WARN after setting it", Status.WARN, manager.getLevel());

        // Change the level to INFO and verify again
        manager.setLevel(Status.INFO);
        assertEquals("Level should be INFO after setting it", Status.INFO, manager.getLevel());

        // Finally, set to ERROR and verify
        manager.setLevel(Status.ERROR);
        assertEquals("Level should be ERROR after setting it", Status.ERROR, manager.getLevel());
    }
}
