package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_getFileNamePattern_3_SBTest {

    @Test
    public void testGetFileNamePattern() {
        // Create a minimal concrete RollingPolicyBase instance via an anonymous subclass
        RollingPolicyBase policy = new RollingPolicyBase() {
            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return true;
            }

            @Override
            public void rollover() {
                // no‑op
            }

            @Override
            public String getActiveFileName() {
                return null;
            }

            @Override
            public void setParent(FileAppender<?> parent) {
                // no‑op
            }
        };

        // Initially the pattern should be null
        assertNull("File name pattern should be null before being set", policy.getFileNamePattern());

        // Define a pattern and set it
        String expectedPattern = "logs/app-%d{yyyy-MM-dd}.%i.log.gz";
        policy.setFileNamePattern(expectedPattern);

        // Verify that getFileNamePattern returns the exact string that was set
        assertEquals("getFileNamePattern should return the pattern that was set",
                expectedPattern, policy.getFileNamePattern());

        // Change the pattern to another value and verify again
        String anotherPattern = "logs/another-%d{HH}.log";
        policy.setFileNamePattern(anotherPattern);
        assertEquals("getFileNamePattern should reflect the most recent pattern",
                anotherPattern, policy.getFileNamePattern());
    }
}
