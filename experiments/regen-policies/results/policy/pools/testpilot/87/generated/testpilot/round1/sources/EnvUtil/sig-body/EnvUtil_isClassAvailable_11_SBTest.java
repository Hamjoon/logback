package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EnvUtil_isClassAvailable_11_SBTest {

    @Test
    public void testIsClassAvailable() {
        // Positive case: a core JDK class that must be present.
        boolean stringAvailable = EnvUtil.isClassAvailable(this.getClass(), "java.lang.String");
        assertTrue("java.lang.String should be reported as available", stringAvailable);

        // Negative case: a class that is highly unlikely to exist.
        boolean bogusAvailable = EnvUtil.isClassAvailable(this.getClass(),
                "com.nonexistent.package.DoesNotExist");
        assertFalse("Non‑existent class should be reported as unavailable", bogusAvailable);
    }
}
