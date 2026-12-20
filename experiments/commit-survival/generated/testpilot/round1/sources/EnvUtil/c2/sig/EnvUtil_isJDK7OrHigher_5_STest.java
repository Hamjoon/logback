package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class EnvUtil_isJDK7OrHigher_5_STest {

    @Test
    public void testIsJDK7OrHigher() throws Exception {
        // Obtain the private static field that holds the cached result.
        Field cachedField = EnvUtil.class.getDeclaredField("JDK7_OR_HIGHER");
        cachedField.setAccessible(true);

        // Remember the original value so we can restore it after the test.
        boolean originalValue = (boolean) cachedField.get(null);

        try {
            // Force the cached value to true and verify the public method reflects it.
            cachedField.set(null, true);
            assertTrue("EnvUtil.isJDK7OrHigher() should return true when the cached flag is true",
                    EnvUtil.isJDK7OrHigher());

            // Force the cached value to false and verify the public method reflects it.
            cachedField.set(null, false);
            assertFalse("EnvUtil.isJDK7OrHigher() should return false when the cached flag is false",
                    EnvUtil.isJDK7OrHigher());
        } finally {
            // Restore the original cached value to avoid side‑effects for other tests.
            cachedField.set(null, originalValue);
        }
    }
}
