package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfClass_9_SBTest {

    @Test
    public void testGetClassLoaderOfClass() {
        // System class loader reference
        ClassLoader systemClassLoader = ClassLoader.getSystemClassLoader();

        // 1. For a core JDK class (bootstrap class loader is represented as null),
        //    Loader#getClassLoaderOfClass should fall back to the system class loader.
        ClassLoader stringClassLoader = Loader.getClassLoaderOfClass(String.class);
        assertNotNull("Loader should never return null", stringClassLoader);
        assertSame("Bootstrap class should map to system class loader", systemClassLoader, stringClassLoader);

        // 2. For a user‑defined class, the method should return the class's own loader.
        ClassLoader testClassLoader = Loader.getClassLoaderOfClass(Loader_getClassLoaderOfClass_9_SBTest.class);
        ClassLoader expectedLoader = Loader_getClassLoaderOfClass_9_SBTest.class.getClassLoader();
        assertNotNull("User class loader should not be null", testClassLoader);
        assertSame("Should return the class's own class loader", expectedLoader, testClassLoader);
    }
}
