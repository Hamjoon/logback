package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class EnvUtil_isJDK21OrHigher_8_STest {

    @Test
    public void testIsJDK21OrHigher() throws Exception {
        String originalVersion = System.getProperty("java.version");
        try {
            // Simulate JDK 21
            System.setProperty("java.version", "21.0.0");
            resetEnvUtilCache();
            assertTrue("Expected true for JDK 21 or higher", EnvUtil.isJDK21OrHigher());

            // Simulate JDK 20
            System.setProperty("java.version", "20.0.2");
            resetEnvUtilCache();
            assertFalse("Expected false for JDK lower than 21", EnvUtil.isJDK21OrHigher());
        } finally {
            // Restore original property
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
            resetEnvUtilCache();
        }
    }

    /**
     * EnvUtil may cache the result of the version check in a private static field.
     * This helper resets any such cached Boolean/boolean fields so that each
     * invocation recomputes the value based on the current {@code java.version}
     * system property.
     */
    private static void resetEnvUtilCache() throws Exception {
        Class<?> clazz = EnvUtil.class;
        for (Field field : clazz.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                if (field.getType() == Boolean.class) {
                    field.set(null, null); // clear cached Boolean
                } else if (field.getType() == boolean.class) {
                    field.setBoolean(null, false); // reset cached primitive
                }
            }
        }
    }
}
