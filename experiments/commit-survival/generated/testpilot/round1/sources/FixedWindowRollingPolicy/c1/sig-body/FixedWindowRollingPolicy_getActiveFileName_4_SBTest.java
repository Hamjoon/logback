package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SBTest {

    @Test
    public void testGetActiveFileName() {
        // Arrange: create a FixedWindowRollingPolicy and configure it
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(new ContextBase());

        // Use a pattern that contains the %i token
        String pattern = "logs/app.%i.log";
        policy.setFileNamePattern(pattern);
        policy.setMinIndex(1);
        policy.setMaxIndex(5);

        // Start the policy so that internal parsing of the pattern occurs
        policy.start();

        // Act: retrieve the active file name
        String activeFileName = policy.getActiveFileName();

        // Assert: the active file name should be the pattern with the %i token removed
        String expectedActiveFileName = "logs/app.log";
        assertEquals("Active file name should be the raw file property derived from the pattern",
                     expectedActiveFileName, activeFileName);
    }
}
