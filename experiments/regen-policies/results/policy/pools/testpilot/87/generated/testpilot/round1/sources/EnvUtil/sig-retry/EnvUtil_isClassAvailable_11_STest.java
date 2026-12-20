package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isClassAvailable_11_STest {

    @Test
    public void testIsClassAvailable() {
        // A class that is definitely on the classpath should be reported as available.
        assertTrue("java.lang.String must be reported as available",
                EnvUtil.isClassAvailable(this.getClass(), "java.lang.String"));

        // A class that does not exist should be reported as unavailable.
        assertFalse("Non‑existent class must be reported as unavailable",
                EnvUtil.isClassAvailable(this.getClass(), "com.example.DoesNotExist"));

        // Null class name – the current implementation throws NPE, so we assert that.
        assertThrows("null class name should cause NullPointerException",
                NullPointerException.class,
                () -> EnvUtil.isClassAvailable(this.getClass(), null));

        // Empty class name – treated as unavailable (ClassNotFoundException is caught internally).
        assertFalse("empty class name must be reported as unavailable",
                EnvUtil.isClassAvailable(this.getClass(), ""));
    }
}
