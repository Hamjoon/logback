package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getEnv_9_SDTest {

    @Test
    public void testGetEnv() {
        // 1. Null key should throw NullPointerException (System.getenv(null) does this)
        try {
            OptionHelper.getEnv(null);
            fail("OptionHelper.getEnv(null) should have thrown NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }

        // 2. Existing environment variable should be returned unchanged
        // Use a variable that is almost always present on all platforms.
        String existingKey = "PATH";
        String expected = System.getenv(existingKey);
        String actual = OptionHelper.getEnv(existingKey);
        assertEquals("getEnv should return the same value as System.getenv for an existing key",
                     expected, actual);

        // 3. Non‑existent key should return null
        String missingKey = "THIS_ENV_VAR_SHOULD_NOT_EXIST_12345";
        assertNull("getEnv should return null for a missing key", OptionHelper.getEnv(missingKey));
    }
}
