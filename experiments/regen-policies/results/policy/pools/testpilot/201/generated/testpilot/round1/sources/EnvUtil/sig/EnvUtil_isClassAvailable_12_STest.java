package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isClassAvailable_12_STest {

    @Test
    public void testIsClassAvailable() {
        // A class that is definitely on the classpath should be reported as available.
        assertTrue("java.util.ArrayList should be available",
                EnvUtil.isClassAvailable(EnvUtil.class, "java.util.ArrayList"));

        // A class that does not exist should be reported as unavailable.
        assertFalse("com.example.NonExistentClass should NOT be available",
                EnvUtil.isClassAvailable(EnvUtil.class, "com.example.NonExistentClass"));

        // Using a different caller class should not affect the result for a standard JDK class.
        assertTrue("java.lang.String should be available regardless of caller class",
                EnvUtil.isClassAvailable(String.class, "java.lang.String"));
    }
}
