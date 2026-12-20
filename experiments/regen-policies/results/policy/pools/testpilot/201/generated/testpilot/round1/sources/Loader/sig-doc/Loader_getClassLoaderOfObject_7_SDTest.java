package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_SDTest {

    // Simple dummy class to obtain a non‑system class loader
    static class Dummy {}

    @Test
    public void testGetClassLoaderOfObject() {
        // 1. Regular object – should return the class loader that loaded its class
        Dummy dummy = new Dummy();
        ClassLoader dummyLoader = Loader.getClassLoaderOfObject(dummy);
        assertSame("Class loader of a regular object must be its class's loader",
                Dummy.class.getClassLoader(), dummyLoader);

        // 2. Null argument – should fall back to the system class loader
        ClassLoader nullLoader = Loader.getClassLoaderOfObject(null);
        assertSame("Null argument should yield the system class loader",
                ClassLoader.getSystemClassLoader(), nullLoader);

        // 3. Passing a ClassLoader instance – should return the same instance
        ClassLoader current = Thread.currentThread().getContextClassLoader();
        ClassLoader loaderFromLoader = Loader.getClassLoaderOfObject(current);
        assertSame("When a ClassLoader is passed, the same instance must be returned",
                current, loaderFromLoader);
    }
}
