package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link StatusBase#getLevel()}.
 *
 * <p>The original test tried to instantiate {@code StatusBase} directly,
 * which is abstract, and used a non‑existent {@code setLevel(int)} method.
 * This version uses the concrete {@link Status} implementation and
 * manipulates the protected {@code level} field via reflection to
 * verify that {@code getLevel()} returns the expected values.</p>
 */
public class StatusBase_getLevel_5_SBTest {

    @Test
    public void testGetLevel() throws Exception {
        // Create a concrete Status instance with the default INFO level (0)
        Status status = new Status(Status.INFO, "default message");

        // Verify the default level is INFO (0)
        assertEquals("Default level should be INFO (0)", 0, status.getLevel());

        // Use reflection to change the protected 'level' field
        Field levelField = StatusBase.class.getDeclaredField("level");
        levelField.setAccessible(true);

        // Change the level to WARN (1) and verify
        levelField.setInt(status, Status.WARN);
        assertEquals("Level after reflection set to WARN (1) should be 1", 1, status.getLevel());

        // Change the level to ERROR (2) and verify
        levelField.setInt(status, Status.ERROR);
        assertEquals("Level after reflection set to ERROR (2) should be 2", 2, status.getLevel());
    }
}
