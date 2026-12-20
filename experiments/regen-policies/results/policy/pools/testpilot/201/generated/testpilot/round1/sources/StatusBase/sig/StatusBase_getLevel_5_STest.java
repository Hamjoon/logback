package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getLevel_5_STest {

    @Test
    public void testGetLevel() {
        // Create a fresh StatusBase instance
        StatusBase status = new StatusBase();

        // By default a new StatusBase should have level INFO (0)
        assertEquals("Default level should be INFO (0)", 0, status.getLevel());

        // Change the level to WARN and verify
        status.setLevel(StatusBase.WARN);
        assertEquals("Level after setting to WARN should be 1", 1, status.getLevel());

        // Change the level to ERROR and verify
        status.setLevel(StatusBase.ERROR);
        assertEquals("Level after setting to ERROR should be 2", 2, status.getLevel());
    }
}
