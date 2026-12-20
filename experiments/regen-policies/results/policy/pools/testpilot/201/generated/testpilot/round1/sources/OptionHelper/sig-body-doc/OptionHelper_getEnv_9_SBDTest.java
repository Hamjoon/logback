package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getEnv_9_SBDTest {

    @Test
    public void testGetEnv() {
        // Verify that a common environment variable is retrieved correctly.
        String path = OptionHelper.getEnv("PATH");
        assertNotNull("Expected PATH environment variable to be present", path);

        // Verify that a non‑existent environment variable yields null.
        String unknown = OptionHelper.getEnv("THIS_ENV_VAR_SHOULD_NOT_EXIST_12345");
        assertNull("Expected unknown environment variable to return null", unknown);
    }
}
