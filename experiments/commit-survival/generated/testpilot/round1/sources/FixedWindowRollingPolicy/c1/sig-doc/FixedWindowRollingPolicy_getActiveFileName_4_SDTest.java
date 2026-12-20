package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FixedWindowRollingPolicy#getActiveFileName()}.
 */
public class FixedWindowRollingPolicy_getActiveFileName_4_SDTest {

    @Test
    public void testGetActiveFileName() {
        // Arrange: create a mock Context (required by FixedWindowRollingPolicy)
        Context mockContext = Mockito.mock(Context.class);

        // Create the policy and configure it
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(mockContext);
        // pattern contains the %i token that will be replaced by the index
        policy.setFileNamePattern("logs/app.%i.log");
        // maxIndex is not used by getActiveFileName but is required for start()
        policy.setMaxIndex(5);
        // Initialise the policy (parses the pattern, etc.)
        policy.start();

        // Act: obtain the active file name
        String activeFileName = policy.getActiveFileName();

        // Assert: the %i token should be replaced with 0 for the active file
        assertEquals("logs/app.0.log", activeFileName);

        // Clean‑up
        policy.stop();
    }
}
