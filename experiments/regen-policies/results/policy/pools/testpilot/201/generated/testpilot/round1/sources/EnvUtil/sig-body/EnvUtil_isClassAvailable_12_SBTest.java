package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isClassAvailable_12_SBTest {

    @Test
    public void testIsClassAvailable() {
        // Positive case: a class that is guaranteed to be on the classpath
        boolean stringAvailable = EnvUtil.isClassAvailable(EnvUtil.class, "java.lang.String");
        assertTrue("java.lang.String should be reported as available", stringAvailable);

        // Negative case: a class that does not exist
        boolean bogusAvailable = EnvUtil.isClassAvailable(EnvUtil.class, "com.nonexistent.FooBarBaz");
        assertFalse("com.nonexistent.FooBarBaz should be reported as unavailable", bogusAvailable);
    }
}
