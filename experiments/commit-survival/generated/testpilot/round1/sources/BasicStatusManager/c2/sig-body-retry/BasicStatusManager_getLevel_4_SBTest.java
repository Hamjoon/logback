package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class BasicStatusManager_getLevel_4_SBTest {

    /**
     * Helper that uses reflection to change the internal {@code level} field of
     * {@link BasicStatusManager}. The class does not expose a public {@code setLevel}
     * method in the version under test, so we have to manipulate the field directly.
     */
    private void setManagerLevel(BasicStatusManager manager, int newLevel) {
        try {
            Field levelField = BasicStatusManager.class.getDeclaredField("level");
            levelField.setAccessible(true);
            levelField.setInt(manager, newLevel);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to set level via reflection", e);
        }
    }

    @Test
    public void testGetLevel() {
        // Create a fresh manager and verify its default level is a known status constant
        BasicStatusManager manager = new BasicStatusManager();
        int defaultLevel = manager.getLevel();
        assertTrue("Default level should be a known status constant",
                defaultLevel == Status.INFO ||
                defaultLevel == Status.WARN ||
                defaultLevel == Status.ERROR);

        // Change the level to WARN and verify getLevel reflects the change
        setManagerLevel(manager, Status.WARN);
        assertEquals("Level should be WARN after setting it", Status.WARN, manager.getLevel());

        // Change the level to INFO and verify again
        setManagerLevel(manager, Status.INFO);
        assertEquals("Level should be INFO after setting it", Status.INFO, manager.getLevel());

        // Finally, set to ERROR and verify
        setManagerLevel(manager, Status.ERROR);
        assertEquals("Level should be ERROR after setting it", Status.ERROR, manager.getLevel());
    }
}
