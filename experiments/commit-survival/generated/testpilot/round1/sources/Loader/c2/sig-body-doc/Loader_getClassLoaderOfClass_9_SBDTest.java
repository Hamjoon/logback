package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfClass_9_SBDTest {

    @Test
    public void testGetClassLoaderOfClass() {
        // 1. Class loaded by the application class loader (non‑null)
        ClassLoader expectedAppCl = Loader.class.getClassLoader();
        ClassLoader actualAppCl = Loader.getClassLoaderOfClass(Loader.class);
        assertNotNull("The class loader for Loader should not be null", actualAppCl);
        assertEquals("Loader.getClassLoaderOfClass should return the class's own loader",
                expectedAppCl, actualAppCl);

        // 2. Class loaded by the bootstrap class loader (null) – e.g., java.lang.String
        ClassLoader expectedSystemCl = ClassLoader.getSystemClassLoader();
        ClassLoader actualSystemCl = Loader.getClassLoaderOfClass(String.class);
        assertEquals("When the class loader is null, the system class loader must be returned",
                expectedSystemCl, actualSystemCl);
    }
}
