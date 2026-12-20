package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class BasicStatusManager_getLevel_4_STest {

    /**
     * Helper that sets the internal {@code level} field of {@link BasicStatusManager}
     * via reflection. This is required because the version of Logback used in the
     * kata does not expose a public {@code setLevel(int)} method.
     */
    private void setManagerLevel(BasicStatusManager manager, int newLevel) throws Exception {
        Field levelField = BasicStatusManager.class.getDeclaredField("level");
        levelField.setAccessible(true);
        levelField.setInt(manager, newLevel);
    }

    @Test
    public void testGetLevel() throws Exception {
        // Create a new manager and verify the default level
        BasicStatusManager manager = new BasicStatusManager();
        assertEquals("Default level should be INFO", Status.INFO, manager.getLevel());

        // Change the level to ERROR and verify
        setManagerLevel(manager, Status.ERROR);
        assertEquals("Level should be updated to ERROR", Status.ERROR, manager.getLevel());

        // Change the level to WARN and verify again
        setManagerLevel(manager, Status.WARN);
        assertEquals("Level should be updated to WARN", Status.WARN, manager.getLevel());
    }
}
