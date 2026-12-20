package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getEnv_9_SDTest {

    @Test
    public void testGetEnv() {
        // Verify that a known environment variable is returned correctly.
        // Pick any existing variable – the test environment is guaranteed to have at least one.
        String existingKey = System.getenv().keySet().stream()
                .findFirst()
                .orElseThrow(() -> new AssertionError("No environment variables available for testing"));
        String expectedValue = System.getenv(existingKey);
        String actualValue = OptionHelper.getEnv(existingKey);
        assertEquals("OptionHelper.getEnv should return the same value as System.getenv for existing keys",
                expectedValue, actualValue);

        // Verify that a non‑existent key yields null.
        String missingKey = "THIS_ENV_VAR_SHOULD_NOT_EXIST_12345";
        assertNull("OptionHelper.getEnv should return null for unknown keys",
                OptionHelper.getEnv(missingKey));
    }
}
