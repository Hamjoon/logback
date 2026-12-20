package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_STest {

    @Test
    public void testGetActiveFileName() {
        // Arrange – create a policy with a simple pattern and known index bounds
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("logs/app.%i.log"); // %i will be replaced by the index
        policy.setMinIndex(0);
        policy.setMaxIndex(3);
        policy.start(); // initialise internal state (e.g., FileNamePattern)

        // Act – obtain the active file name
        String activeFileName = policy.getActiveFileName();

        // Assert – the active file name must correspond to the minimum index (0)
        assertEquals("logs/app.0.log", activeFileName);

        // Clean‑up
        policy.stop();
    }
}
