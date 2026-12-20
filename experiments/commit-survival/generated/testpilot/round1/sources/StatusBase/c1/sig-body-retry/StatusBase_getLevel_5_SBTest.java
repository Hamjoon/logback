package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getLevel_5_SBTest {

    @Test
    public void testGetLevel() {
        // Define a test level (using a value that is not the default)
        int testLevel = 7;

        // Create a concrete instance of StatusBase via an anonymous subclass,
        // supplying the level through the protected constructor.
        StatusBase status = new StatusBase(testLevel, "test message", null) {};

        // Verify that getLevel returns the value we set via the constructor
        assertEquals(
                "The level returned by getLevel() should match the value set via constructor",
                testLevel,
                status.getLevel()
        );
    }
}
