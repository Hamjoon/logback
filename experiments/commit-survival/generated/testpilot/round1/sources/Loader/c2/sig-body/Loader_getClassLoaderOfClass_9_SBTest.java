package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfClass_9_SBTest {

    @Test
    public void testGetClassLoaderOfClass() {
        // Case 1: a class loaded by the application class loader (non‑null)
        ClassLoader expected = this.getClass().getClassLoader();
        ClassLoader actual = Loader.getClassLoaderOfClass(Loader_getClassLoaderOfClass_9_SBTest.class);
        assertSame("Class loader of the test class should be returned unchanged", expected, actual);

        // Case 2: a bootstrap class (null class loader) – should fall back to the system class loader
        ClassLoader system = ClassLoader.getSystemClassLoader();
        ClassLoader actualSystem = Loader.getClassLoaderOfClass(Object.class);
        assertNotNull("Fallback to system class loader must not be null", actualSystem);
        assertSame("Bootstrap class should resolve to the system class loader", system, actualSystem);
    }
}
