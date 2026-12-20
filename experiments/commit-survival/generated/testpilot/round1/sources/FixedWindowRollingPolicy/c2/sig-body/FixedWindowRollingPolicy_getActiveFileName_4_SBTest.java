package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SBTest {

    @Test
    public void testGetActiveFileName() {
        // Arrange: create the policy and configure it
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(new ContextBase());

        // The pattern contains the %i token that FixedWindowRollingPolicy expects
        String pattern = "logs/app-%i.log";
        policy.setFileNamePattern(pattern);
        policy.setMinIndex(1);
        policy.setMaxIndex(5);

        // Starting the policy is required for internal validation, but does not alter the raw file property
        policy.start();

        // Act: retrieve the active file name
        String activeFileName = policy.getActiveFileName();

        // Assert: the active file name should be exactly the raw file property that was set
        assertEquals("The active file name should match the raw file property set via setFileNamePattern",
                     pattern, activeFileName);
    }
}
