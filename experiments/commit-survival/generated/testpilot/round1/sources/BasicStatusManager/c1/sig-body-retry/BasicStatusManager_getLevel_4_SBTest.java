package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class BasicStatusManager_getLevel_4_SBTest {

    /**
     * Utility that forces the {@code level} field of {@link BasicStatusManager}
     * to a given value via reflection. This is used because the public
     * {@code setLevel(int)} method is not available in the version of
     * {@code BasicStatusManager} under test.
     */
    private void setLevelReflectively(BasicStatusManager manager, int level) {
        try {
            Field levelField = BasicStatusManager.class.getDeclaredField("level");
            levelField.setAccessible(true);
            levelField.setInt(manager, level);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to set level reflectively: " + e.getMessage());
        }
    }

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
        setLevelReflectively(manager, Status.WARN);
        assertEquals("Level should be WARN after setting it", Status.WARN, manager.getLevel());

        // Change the level to INFO and verify
        setLevelReflectively(manager, Status.INFO);
        assertEquals("Level should be INFO after setting it", Status.INFO, manager.getLevel());

        // Change the level to ERROR and verify
        setLevelReflectively(manager, Status.ERROR);
        assertEquals("Level should be ERROR after setting it", Status.ERROR, manager.getLevel());
    }
}
