package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getEnv_9_SDTest {

    @Test
    public void testGetEnv() {
        // Case 1: null key should return null
        assertNull("getEnv(null) should return null", OptionHelper.getEnv(null));

        // Case 2: a key that is extremely unlikely to exist should also return null
        String unlikelyKey = "THIS_ENV_VAR_SHOULD_NOT_EXIST_12345";
        assertNull("getEnv with a non‑existent key should return null", OptionHelper.getEnv(unlikelyKey));
    }
}
