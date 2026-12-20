package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isClassAvailable_11_STest {

    @Test
    public void testIsClassAvailable() {
        // A class that is guaranteed to be on the classpath.
        assertTrue("java.lang.String should be available",
                EnvUtil.isClassAvailable(EnvUtil_isClassAvailable_11_STest.class, "java.lang.String"));

        // A class that does not exist.
        assertFalse("non.existent.Foo should NOT be available",
                EnvUtil.isClassAvailable(EnvUtil_isClassAvailable_11_STest.class, "non.existent.Foo"));

        // Null class name – the method should handle it gracefully and return false.
        assertFalse("null class name should return false",
                EnvUtil.isClassAvailable(EnvUtil_isClassAvailable_11_STest.class, null));
    }
}
