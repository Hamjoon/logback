package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SBTest {

    @Test
    public void testGetActiveFileName() {
        // Arrange: create a FixedWindowRollingPolicy and configure the active file name
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        String expectedActiveFile = "logs/app.log";

        // The method getActiveFileName() simply returns the value set via setFile()
        policy.setFile(expectedActiveFile);

        // Act: retrieve the active file name
        String actualActiveFile = policy.getActiveFileName();

        // Assert: the returned value should match the one we set
        assertEquals("The active file name should be the one provided via setFile()", 
                     expectedActiveFile, actualActiveFile);
    }
}
