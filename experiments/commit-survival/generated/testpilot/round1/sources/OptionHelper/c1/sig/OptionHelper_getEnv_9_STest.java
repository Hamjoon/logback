package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getEnv_9_STest {

    @Test
    public void testGetEnv() {
        // Case 1: null key should return null
        assertNull("getEnv(null) must return null", OptionHelper.getEnv(null));

        // Case 2: a regular environment variable should be delegated to System.getenv
        // Use a variable that is very likely to exist on most platforms.
        String key = "PATH";
        String expected = System.getenv(key);
        String actual = OptionHelper.getEnv(key);
        assertEquals("getEnv should return the same value as System.getenv for key " + key, expected, actual);
    }
}
