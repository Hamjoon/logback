package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class BasicStatusManager_getLevel_4_SBTest {

    @Test
    public void testGetLevel() {
        // Create a fresh manager
        BasicStatusManager manager = new BasicStatusManager();

        // Verify the default level is within the expected range (INFO, WARN or ERROR)
        int defaultLevel = manager.getLevel();
        assertTrue("Default level should be a valid status level",
                defaultLevel == Status.INFO ||
                defaultLevel == Status.WARN ||
                defaultLevel == Status.ERROR);

        // Change the level to WARN and verify
        manager.setLevel(Status.WARN);
        assertEquals("Level should be WARN after setting it", Status.WARN, manager.getLevel());

        // Change the level to INFO and verify
        manager.setLevel(Status.INFO);
        assertEquals("Level should be INFO after setting it", Status.INFO, manager.getLevel());

        // Change the level to ERROR and verify
        manager.setLevel(Status.ERROR);
        assertEquals("Level should be ERROR after setting it", Status.ERROR, manager.getLevel());
    }
}
