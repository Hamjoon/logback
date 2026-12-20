package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isClassAvailable_11_SBTest {

    @Test
    public void testIsClassAvailable() {
        // Positive case: a class that is guaranteed to be on the classpath
        boolean stringAvailable = EnvUtil.isClassAvailable(EnvUtil.class, "java.lang.String");
        assertTrue("java.lang.String should be reported as available", stringAvailable);

        // Negative case: a class that does not exist
        boolean bogusAvailable = EnvUtil.isClassAvailable(EnvUtil.class, "non.existent.FooBarBaz");
        assertFalse("non.existent.FooBarBaz should be reported as unavailable", bogusAvailable);
    }
}
