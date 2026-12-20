package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfClass_9_SBTest {

    @Test
    public void testGetClassLoaderOfClass() {
        // 1. Class with a non‑null class loader (the test class itself)
        ClassLoader expectedLoader = Loader_getClassLoaderOfClass_9_SBTest.class.getClassLoader();
        assertNotNull("The test class should have a non‑null class loader", expectedLoader);
        ClassLoader actualLoader = Loader.getClassLoaderOfClass(Loader_getClassLoaderOfClass_9_SBTest.class);
        assertSame("Loader#getClassLoaderOfClass should return the class's own loader", expectedLoader, actualLoader);

        // 2. Class loaded by the bootstrap class loader (e.g., java.lang.String)
        // Its getClassLoader() returns null, so the method should fall back to the system class loader.
        ClassLoader systemLoader = ClassLoader.getSystemClassLoader();
        ClassLoader fallbackLoader = Loader.getClassLoaderOfClass(String.class);
        assertSame("Bootstrap classes should map to the system class loader", systemLoader, fallbackLoader);
    }
}
