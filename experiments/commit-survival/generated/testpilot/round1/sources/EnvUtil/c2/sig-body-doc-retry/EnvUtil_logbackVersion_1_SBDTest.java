package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_logbackVersion_1_SBDTest {

    @Test
    public void testLogbackVersion() {
        // Call the method under test.
        String version = EnvUtil.logbackVersion();

        // Verify that a version string is returned.
        assertNotNull("logbackVersion() should not return null", version);
        assertFalse("logbackVersion() should not return an empty string", version.isEmpty());

        // The version string is expected to contain at least one dot (e.g., "1.2.3").
        assertTrue("logbackVersion() should contain a dot separating major/minor parts", version.contains("."));
    }
}
