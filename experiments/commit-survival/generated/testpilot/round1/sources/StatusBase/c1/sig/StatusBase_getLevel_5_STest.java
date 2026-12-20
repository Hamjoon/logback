package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getLevel_5_STest {

    @Test
    public void testGetLevel() {
        // Default constructor should initialise the level to INFO (0)
        StatusBase defaultStatus = new StatusBase();
        assertEquals("Default level should be INFO", Status.INFO, defaultStatus.getLevel());

        // Constructor with explicit level WARN (1)
        StatusBase warnStatus = new StatusBase(Status.WARN, "A warning");
        assertEquals("Level should be WARN", Status.WARN, warnStatus.getLevel());

        // Constructor with explicit level ERROR (2)
        StatusBase errorStatus = new StatusBase(Status.ERROR, "An error", new RuntimeException("test"));
        assertEquals("Level should be ERROR", Status.ERROR, errorStatus.getLevel());
    }
}
