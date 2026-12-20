package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK5_3_STest {

    @Test
    public void testIsJDK5() {
        // On any modern JVM (Java 6+), EnvUtil.isJDK5() must return false.
        // This assertion is deterministic regardless of the environment where the test runs.
        boolean result = EnvUtil.isJDK5();
        assertFalse("EnvUtil.isJDK5() should be false on JDK versions newer than 5", result);
    }
}
