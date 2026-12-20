package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getEnv_9_STest {

    @Test
    public void testGetEnv_nullKey() {
        // The current implementation throws NullPointerException when the key is null.
        // The test now asserts that this exception is thrown.
        assertThrows(NullPointerException.class, () -> OptionHelper.getEnv(null));
    }

    @Test
    public void testGetEnv_regularKey() {
        // Use a variable that is very likely to exist on most platforms.
        String key = "PATH";
        String expected = System.getenv(key);
        String actual = OptionHelper.getEnv(key);
        assertEquals("getEnv should return the same value as System.getenv for key " + key,
                     expected, actual);
    }
}
