package ch.qos.logback.core.util;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class Loader_isClassLoadable_8_SBDTest {

    @Test
    public void testIsClassLoadable() {
        // Use a real Context implementation that provides a class loader
        ContextBase context = new ContextBase();

        // A class that is guaranteed to be present
        assertTrue("java.lang.String should be loadable",
                Loader.isClassLoadable("java.lang.String", context));

        // A class that does not exist
        assertFalse("com.nonexistent.FooBarBaz should NOT be loadable",
                Loader.isClassLoadable("com.nonexistent.FooBarBaz", context));
    }
}
