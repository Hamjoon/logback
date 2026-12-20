package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfClass_9_SDTest {

    @Test
    public void testGetClassLoaderOfClass() {
        // 1. Class with a non‑null class loader (the test class itself)
        ClassLoader expected = Loader_getClassLoaderOfClass_9_SDTest.class.getClassLoader();
        ClassLoader actual = Loader.getClassLoaderOfClass(Loader_getClassLoaderOfClass_9_SDTest.class);
        assertSame("The loader of the given class should be returned", expected, actual);

        // 2. Class loaded by the bootstrap class loader (null loader) – should fall back to system loader
        ClassLoader systemCl = ClassLoader.getSystemClassLoader();
        ClassLoader actualForString = Loader.getClassLoaderOfClass(String.class);
        assertSame("When the class loader is null, the system class loader must be returned",
                systemCl, actualForString);
    }
}
