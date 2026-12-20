package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelper_getEnv_9_STest {

    @Test
    public void testGetEnv() {
        // 1. Null key should return null
        assertNull("getEnv(null) must return null", OptionHelper.getEnv(null));

        // 2. Existing environment variable should be returned unchanged
        // Choose a variable that is almost always present on typical OSes.
        String knownKey = "PATH";
        String expected = System.getenv(knownKey);
        // If PATH is not defined (unlikely), fall back to HOME or USER
        if (expected == null) {
            knownKey = "HOME";
            expected = System.getenv(knownKey);
        }
        if (expected == null) {
            knownKey = "USER";
            expected = System.getenv(knownKey);
        }
        // Only perform the assertion when we actually have a known variable
        if (expected != null) {
            String actual = OptionHelper.getEnv(knownKey);
            assertNotNull("getEnv should return a non‑null value for existing key", actual);
            assertEquals("getEnv should return the exact system environment value", expected, actual);
        }

        // 3. Non‑existent environment variable should return null
        String unknownKey = "THIS_ENV_VAR_SHOULD_NOT_EXIST_12345";
        assertNull("getEnv should return null for unknown keys", OptionHelper.getEnv(unknownKey));
    }
}
