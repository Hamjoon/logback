package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getEnv_9_SDTest {

    @Test
    public void testGetEnv_nullKeyThrowsNullPointerException() {
        try {
            OptionHelper.getEnv(null);
            fail("Expected NullPointerException when key is null");
        } catch (NullPointerException e) {
            // expected outcome
        }
    }

    @Test
    public void testGetEnv_nonExistentKeyReturnsNull() {
        // a key that is extremely unlikely to exist should return null
        String unlikelyKey = "THIS_ENV_VAR_SHOULD_NOT_EXIST_12345";
        assertNull("getEnv with a non‑existent key should return null",
                OptionHelper.getEnv(unlikelyKey));
    }
}
