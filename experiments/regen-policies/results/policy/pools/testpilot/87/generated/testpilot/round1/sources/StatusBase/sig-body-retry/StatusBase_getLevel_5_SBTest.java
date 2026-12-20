package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getLevel_5_SBTest {

    @Test
    public void testGetLevel() {
        // Arrange: create a concrete Status instance (Status extends the abstract StatusBase)
        int expectedLevel = 5;
        Status status = new Status(expectedLevel, "sample message", this);

        // Act: retrieve the level via the getter
        int actualLevel = status.getLevel();

        // Assert: the returned level must match the one supplied to the constructor
        assertEquals("The level returned by getLevel() should match the constructor argument",
                     expectedLevel, actualLevel);
    }
}
