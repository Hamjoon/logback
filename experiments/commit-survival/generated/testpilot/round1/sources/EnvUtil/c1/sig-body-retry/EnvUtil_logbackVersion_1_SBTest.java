package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_logbackVersion_1_SBTest {

    @Test
    public void testLogbackVersion() {
        // Call the method under test – it should return a non‑null version string.
        String version = EnvUtil.logbackVersion();

        // Verify the result is not null and not empty.
        assertNotNull("logbackVersion() should not return null", version);
        assertFalse("logbackVersion() should not return an empty string", version.isEmpty());
    }
}
