package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_logbackVersion_1_SBTest {

    @Test
    public void testLogbackVersionFallback() {
        // In the test environment the package implementation version is not set,
        // and the private module lookup returns null, so the expected result is null.
        String version = EnvUtil.logbackVersion();
        assertNull("Expected logbackVersion() to return null when no version information is available", version);
    }
}
