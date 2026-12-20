package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getEnv_9_STest {

    @Test
    public void testGetEnvExistingAndMissingKeys() {
        // 1. Known environment variable should be returned unchanged
        String knownKey = "PATH"; // common on most OSes
        String expected = System.getenv(knownKey);
        String actual = OptionHelper.getEnv(knownKey);
        // If the environment actually contains the key, the values must match
        if (expected != null) {
            assertEquals(
                "OptionHelper.getEnv should return the same value as System.getenv for existing keys",
                expected,
                actual
            );
        } else {
            // On very restricted environments PATH may be absent; in that case both should be null
            assertNull(
                "Both System.getenv and OptionHelper.getEnv should return null for missing PATH",
                actual
            );
        }

        // 2. Unknown environment variable should return null
        String unknownKey = "THIS_ENV_VAR_SHOULD_NOT_EXIST_12345";
        assertNull(
            "OptionHelper.getEnv should return null for a non‑existent key",
            OptionHelper.getEnv(unknownKey)
        );
    }

    @Test
    public void testGetEnvNullKey() {
        // 3. Null key should throw NullPointerException (as System.getenv does)
        assertThrows(
            NullPointerException.class,
            () -> OptionHelper.getEnv(null)
        );
    }
}
