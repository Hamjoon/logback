package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class EnvUtil_isJDK6OrHigher_4_SBTest {

    @Test
    public void testIsJDK6OrHigher() throws Exception {
        // Obtain the private static field that holds the computed JDK version.
        Field jdkVersionField = EnvUtil.class.getDeclaredField("JDK_VERSION");
        jdkVersionField.setAccessible(true);
        int originalVersion = (int) jdkVersionField.get(null);

        try {
            // Simulate a JDK version lower than 6 and verify the method returns false.
            jdkVersionField.setInt(null, 5);
            assertFalse("EnvUtil.isJDK6OrHigher() should be false for JDK 5", EnvUtil.isJDK6OrHigher());

            // Simulate exactly JDK 6 and verify the method returns true.
            jdkVersionField.setInt(null, 6);
            assertTrue("EnvUtil.isJDK6OrHigher() should be true for JDK 6", EnvUtil.isJDK6OrHigher());

            // Simulate a higher JDK version (e.g., 11) and verify the method still returns true.
            jdkVersionField.setInt(null, 11);
            assertTrue("EnvUtil.isJDK6OrHigher() should be true for JDK 11", EnvUtil.isJDK6OrHigher());
        } finally {
            // Restore the original JDK version to avoid side‑effects on other tests.
            jdkVersionField.setInt(null, originalVersion);
        }
    }
}
