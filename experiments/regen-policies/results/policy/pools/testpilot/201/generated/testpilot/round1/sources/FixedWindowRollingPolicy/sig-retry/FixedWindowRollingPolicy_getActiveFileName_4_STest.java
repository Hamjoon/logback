package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_STest {

    @Test
    public void testGetActiveFileName() {
        // Arrange – create a rolling policy with a known parent raw file name
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(new ContextBase());

        // The pattern used for rolled files (the %i token will be replaced by the index)
        policy.setFileNamePattern("target/test.log.%i");
        // The active file that the appender writes to – this is what getActiveFileName should return
        String expectedActiveFile = "target/test.log";
        // FixedWindowRollingPolicy does not expose a setParentRawFileProperty method;
        // the correct API is setParentFileName.
        policy.setParentFileName(expectedActiveFile);

        // maxIndex is required for the policy to start correctly
        policy.setMaxIndex(5);

        // Act – start the policy (initialises internal state) and query the active file name
        policy.start();
        assertTrue("Policy should be started", policy.isStarted());

        String actualActiveFile = policy.getActiveFileName();

        // Assert – the active file name reported by the policy matches the one we supplied
        assertEquals("Active file name should be the parent raw file property",
                expectedActiveFile, actualActiveFile);
    }
}
