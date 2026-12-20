package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfClass_9_SBDTest {

    @Test
    public void testGetClassLoaderOfClass() {
        // 1. Class with a non‑null class loader (a class loaded from the application classpath)
        ClassLoader expectedAppClassLoader = Loader.class.getClassLoader();
        ClassLoader actualAppClassLoader = Loader.getClassLoaderOfClass(Loader.class);
        assertSame("The loader for Loader.class should be returned unchanged", 
                   expectedAppClassLoader, actualAppClassLoader);

        // 2. Class loaded by the bootstrap class loader (its class loader is null)
        //    According to the contract, the system class loader should be returned instead.
        ClassLoader expectedSystemClassLoader = ClassLoader.getSystemClassLoader();
        ClassLoader actualSystemClassLoader = Loader.getClassLoaderOfClass(Object.class);
        assertSame("For bootstrap classes the system class loader should be returned", 
                   expectedSystemClassLoader, actualSystemClassLoader);
    }
}
