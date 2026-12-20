package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Loader_isClassLoadable_8_SBTest {

    @Test
    public void testIsClassLoadable() {
        // Use a mock Context to avoid any side‑effects if Loader.loadClass consults it.
        Context mockContext = Mockito.mock(Context.class);

        // A class that is guaranteed to be on the classpath.
        boolean existing = Loader.isClassLoadable("java.lang.String", mockContext);
        assertTrue("java.lang.String should be loadable", existing);

        // A class that does not exist.
        boolean missing = Loader.isClassLoadable("com.nonexistent.FooBarBaz", mockContext);
        assertFalse("Non‑existent class should not be loadable", missing);
    }
}
