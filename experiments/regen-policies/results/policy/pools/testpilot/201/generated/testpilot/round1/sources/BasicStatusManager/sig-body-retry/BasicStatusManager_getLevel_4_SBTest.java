package ch.qos.logback.core;

import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class BasicStatusManager_getLevel_4_SBTest {

    @Test
    public void testGetLevel() {
        // Create a fresh manager
        BasicStatusManager manager = new BasicStatusManager();

        // Verify the default level (implementation‑defined, but we can at least read it)
        int defaultLevel = manager.getLevel();

        // Change the level to INFO and verify
        manager.setLevel(Status.INFO);
        assertEquals("Level should be INFO after setLevel(INFO)", Status.INFO, manager.getLevel());

        // Change the level to WARN and verify
        manager.setLevel(Status.WARN);
        assertEquals("Level should be WARN after setLevel(WARN)", Status.WARN, manager.getLevel());

        // Adding a status must not affect the stored level
        manager.add(new ErrorStatus("test error", null));
        assertEquals("Level should remain WARN after adding a status", Status.WARN, manager.getLevel());

        // Finally, restore the original level and ensure it matches the initial read value
        manager.setLevel(defaultLevel);
        assertEquals("Level should be restored to the original default", defaultLevel, manager.getLevel());
    }
}
