package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SDTest {

    @Test
    public void testGetActiveFileName() {
        // Arrange: create a FixedWindowRollingPolicy with a simple pattern containing %i
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        ContextBase context = new ContextBase();
        policy.setContext(context);
        // FixedWindowRollingPolicy expects a String pattern, not a FileNamePattern instance
        policy.setFileNamePattern("logs/app.%i.log");
        // The default min/max indices are fine, but we set them explicitly for clarity
        policy.setMinIndex(1);
        policy.setMaxIndex(3);
        policy.start();

        // Verify that the policy started correctly
        assertTrue("Policy should be started", policy.isStarted());

        // Act: obtain the active file name
        String activeFileName = policy.getActiveFileName();

        // Assert: the active file name should be the pattern with %i replaced by 0
        assertEquals("logs/app.0.log", activeFileName);

        // Clean up
        policy.stop();
    }
}
