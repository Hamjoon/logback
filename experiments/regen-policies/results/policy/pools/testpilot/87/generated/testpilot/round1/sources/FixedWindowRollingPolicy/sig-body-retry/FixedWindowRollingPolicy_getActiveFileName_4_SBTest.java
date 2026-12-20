package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SBTest {

    @Test
    public void testGetActiveFileName() {
        // Arrange: create a FixedWindowRollingPolicy and configure the active file name
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // In Logback the active file name is supplied via the file name pattern.
        // The method to set it is setFileNamePattern(String).
        String expectedActiveFile = "logs/app.log";
        policy.setFileNamePattern(expectedActiveFile);

        // Act: retrieve the active file name
        String actualActiveFile = policy.getActiveFileName();

        // Assert: the returned value should match the one we set
        assertEquals(
                "The active file name should be the one provided via setFileNamePattern()",
                expectedActiveFile,
                actualActiveFile
        );
    }
}
