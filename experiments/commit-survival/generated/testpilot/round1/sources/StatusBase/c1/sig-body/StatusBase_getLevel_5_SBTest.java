package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getLevel_5_SBTest {

    @Test
    public void testGetLevel() {
        // Create a concrete instance of StatusBase
        StatusBase status = new StatusBase();

        // Define a test level (using a value that is not the default)
        int testLevel = 7;

        // Set the level via the public setter
        status.setLevel(testLevel);

        // Verify that getLevel returns the value we set
        assertEquals("The level returned by getLevel() should match the value set via setLevel()", 
                     testLevel, status.getLevel());
    }
}
