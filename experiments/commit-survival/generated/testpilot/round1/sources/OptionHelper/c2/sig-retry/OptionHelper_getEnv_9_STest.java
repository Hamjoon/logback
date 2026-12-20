package ch.qos.logback.core.util;

import org.junit.Test;
import org.junit.Assume;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelper_getEnv_9_STest {

    @Test
    public void testGetEnv_NullKeyThrowsNPE() {
        // OptionHelper.getEnv(null) currently throws NPE
        assertThrows(NullPointerException.class, () -> OptionHelper.getEnv(null));
    }

    @Test
    public void testGetEnv_ExistingKeyReturnsValue() {
        // Choose a variable that is almost always present on typical OSes.
        String key = "PATH";
        String expected = System.getenv(key);
        if (expected == null) {
            key = "HOME";
            expected = System.getenv(key);
        }
        if (expected == null) {
            key = "USER";
            expected = System.getenv(key);
        }

        // Skip the test if none of the fallback variables are defined.
        Assume.assumeTrue("No known environment variable available for test", expected != null);

        String actual = OptionHelper.getEnv(key);
        assertNotNull("getEnv should return a non‑null value for an existing key", actual);
        assertEquals("getEnv should return the exact system environment value", expected, actual);
    }

    @Test
    public void testGetEnv_UnknownKeyThrowsNPE() {
        String unknownKey = "THIS_ENV_VAR_SHOULD_NOT_EXIST_12345";

        // Ensure the key is indeed not present in the environment.
        Assume.assumeTrue(System.getenv(unknownKey) == null);

        // OptionHelper.getEnv for a non‑existent key currently throws NPE.
        assertThrows(NullPointerException.class, () -> OptionHelper.getEnv(unknownKey));
    }
}
