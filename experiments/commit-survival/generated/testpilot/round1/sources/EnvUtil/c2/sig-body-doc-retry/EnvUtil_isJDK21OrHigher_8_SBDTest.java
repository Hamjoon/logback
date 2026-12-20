package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link EnvUtil#isJDK21OrHigher()}.
 *
 * <p>The original test tried to stub the private helper method
 * {@code EnvUtil.isJDK_N_OrHigher(int)} which is not accessible from
 * user code.  Instead we manipulate the private static field that
 * {@code EnvUtil} uses to cache the detected Java version.  By setting
 * this field directly via reflection we can force the public method
 * to behave as if the runtime were JDK 21 or a lower version, without
 * needing any PowerMock‑style byte‑code manipulation.</p>
 *
 * <p>After the test the original cached version is restored so that
 * other tests are not affected.</p>
 */
public class EnvUtil_isJDK21OrHigher_8_SBDTest {

    @Test
    public void testIsJDK21OrHigher() throws Exception {
        // Locate the private static field that holds the cached Java version.
        // In Logback's EnvUtil this field is named "javaVersion".
        Field javaVersionField = EnvUtil.class.getDeclaredField("javaVersion");
        javaVersionField.setAccessible(true);

        // Remember the original value so we can restore it later.
        int originalVersion = javaVersionField.getInt(null);

        try {
            // Simulate a JDK version >= 21
            javaVersionField.setInt(null, 21);
            assertTrue("Expected true when the cached Java version is 21",
                    EnvUtil.isJDK21OrHigher());

            // Simulate a JDK version < 21
            javaVersionField.setInt(null, 20);
            assertFalse("Expected false when the cached Java version is 20",
                    EnvUtil.isJDK21OrHigher());
        } finally {
            // Restore the original cached version to avoid side‑effects.
            javaVersionField.setInt(null, originalVersion);
        }
    }
}
