package ch.qos.logback.core;

import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class BasicStatusManager_getLevel_4_STest {

    @Test
    public void testGetLevel() throws Exception {
        BasicStatusManager manager = new BasicStatusManager();

        // Verify the default level (logback uses INFO as the default)
        assertEquals("Default level should be INFO", Status.INFO, manager.getLevel());

        // Change the level to WARN via reflection and verify
        setLevel(manager, Status.WARN);
        assertEquals("Level should be updated to WARN", Status.WARN, manager.getLevel());

        // Change the level to ERROR via reflection and verify
        setLevel(manager, Status.ERROR);
        assertEquals("Level should be updated to ERROR", Status.ERROR, manager.getLevel());

        // Reset back to INFO and verify
        setLevel(manager, Status.INFO);
        assertEquals("Level should be reset to INFO", Status.INFO, manager.getLevel());
    }

    /**
     * Uses reflection to modify the private {@code level} field of {@link BasicStatusManager}.
     *
     * @param manager the manager whose level should be changed
     * @param level   the new level (use constants from {@link Status})
     * @throws Exception if reflection fails
     */
    private void setLevel(BasicStatusManager manager, int level) throws Exception {
        Field levelField = BasicStatusManager.class.getDeclaredField("level");
        levelField.setAccessible(true);
        levelField.setInt(manager, level);
    }
}
