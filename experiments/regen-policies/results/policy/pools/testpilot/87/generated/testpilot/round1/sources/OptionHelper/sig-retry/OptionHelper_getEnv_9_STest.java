package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getEnv_9_STest {

    @Test
    public void testGetEnv() {
        // 1. Existing environment variable – should return the same value as System.getenv()
        String knownKey = "PATH";
        String expected = System.getenv(knownKey);
        String actual = OptionHelper.getEnv(knownKey);
        assertEquals(expected, actual);

        // 2. Non‑existent environment variable – should return null
        String unknownKey = "NON_EXISTENT_ENV_VAR_" + java.util.UUID.randomUUID()
                .toString().replace("-", "");
        assertNull(OptionHelper.getEnv(unknownKey));

        // 3. Null key – OptionHelper.getEnv(null) throws NullPointerException
        // (the original implementation does not handle a null argument gracefully)
        assertThrows(NullPointerException.class, () -> OptionHelper.getEnv(null));
    }
}
