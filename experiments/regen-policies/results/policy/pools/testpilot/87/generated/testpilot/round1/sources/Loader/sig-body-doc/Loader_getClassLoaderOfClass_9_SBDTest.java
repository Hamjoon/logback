package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfClass_9_SBDTest {

    @Test
    public void testGetClassLoaderOfClass() {
        // 1. Class with a non‑null class loader (the test class itself)
        ClassLoader expected = Loader_getClassLoaderOfClass_9_SBDTest.class.getClassLoader();
        ClassLoader actual = Loader.getClassLoaderOfClass(Loader_getClassLoaderOfClass_9_SBDTest.class);
        assertSame("The loader returned should be the class's own loader", expected, actual);

        // 2. Bootstrap class (null class loader) – should fall back to the system class loader
        ClassLoader systemCl = ClassLoader.getSystemClassLoader();
        ClassLoader actualBootstrap = Loader.getClassLoaderOfClass(String.class);
        assertSame("Bootstrap classes should resolve to the system class loader", systemCl, actualBootstrap);
    }
}
