package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link BasicStatusManager#getLevel()}.
 *
 * The original test tried to call {@code setLevel(int)} which does not exist
 * in the version of Logback used for the kata.  To verify that the level can
 * be changed we set the private {@code level} field via reflection.
 */
public class BasicStatusManager_getLevel_4_STest {

    @Test
    public void testGetLevel() throws Exception {
        // Create a new BasicStatusManager instance
        BasicStatusManager statusManager = new BasicStatusManager();

        // Verify the default level (logback defaults to INFO)
        assertEquals("Default level should be INFO", Status.INFO, statusManager.getLevel());

        // Change the level to ERROR and verify
        setLevelViaReflection(statusManager, Status.ERROR);
        assertEquals("Level should be set to ERROR", Status.ERROR, statusManager.getLevel());

        // Change the level to WARN and verify
        setLevelViaReflection(statusManager, Status.WARN);
        assertEquals("Level should be set to WARN", Status.WARN, statusManager.getLevel());
    }

    /**
     * Helper that uses reflection to set the private {@code level} field of
     * {@link BasicStatusManager}. This works regardless of whether a public
     * {@code setLevel(int)} method is present.
     *
     * @param manager the manager whose level should be changed
     * @param level   the new level (one of {@link Status} constants)
     * @throws Exception if reflection fails
     */
    private static void setLevelViaReflection(BasicStatusManager manager, int level) throws Exception {
        Field levelField = BasicStatusManager.class.getDeclaredField("level");
        levelField.setAccessible(true);
        levelField.setInt(manager, level);
    }
}
