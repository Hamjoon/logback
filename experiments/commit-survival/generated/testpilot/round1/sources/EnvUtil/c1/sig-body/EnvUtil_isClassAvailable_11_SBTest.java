package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link EnvUtil#isClassAvailable(Class, String)}.
 */
public class EnvUtil_isClassAvailable_11_SBTest {

    @Test
    public void testIsClassAvailable() {
        // Positive case: a core JDK class that is guaranteed to be present.
        boolean stringAvailable = EnvUtil.isClassAvailable(this.getClass(), "java.lang.String");
        assertTrue("java.lang.String should be reported as available", stringAvailable);

        // Negative case: a class that does not exist.
        boolean bogusAvailable = EnvUtil.isClassAvailable(this.getClass(), "non.existent.FooBarBaz");
        assertFalse("non.existent.FooBarBaz should be reported as unavailable", bogusAvailable);
    }
}
