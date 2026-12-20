package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_getFileNamePattern_3_STest {

    @Test
    public void testGetFileNamePattern() {
        // Create a minimal concrete RollingPolicyBase implementation
        RollingPolicyBase rollingPolicy = new RollingPolicyBase() {
            @Override
            public String getActiveFileName() {
                return null;
            }

            @Override
            public void rollover() {
                // no‑op for test
            }
        };

        // Provide a context required by setFileNamePattern()
        rollingPolicy.setContext(new ContextBase());

        // Before any pattern is set, the getter should return null
        assertNull("FileNamePattern should be null before being set", rollingPolicy.getFileNamePattern());

        // Define a pattern and set it
        String expectedPattern = "log-%d{yyyy-MM-dd}.%i.gz";
        rollingPolicy.setFileNamePattern(expectedPattern);

        // The getter must now return the exact pattern that was set
        assertEquals("FileNamePattern should match the pattern that was set",
                expectedPattern, rollingPolicy.getFileNamePattern());
    }
}
