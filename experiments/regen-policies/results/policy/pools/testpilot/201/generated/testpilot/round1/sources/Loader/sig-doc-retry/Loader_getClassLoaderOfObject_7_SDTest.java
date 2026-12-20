package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_SDTest {

    // Simple dummy class to obtain a non‑system class loader
    static class Dummy {}

    @Test
    public void testGetClassLoaderOfObject_regularObject() {
        // 1. Regular object – should return the class loader that loaded its class
        Dummy dummy = new Dummy();
        ClassLoader dummyLoader = Loader.getClassLoaderOfObject(dummy);
        assertSame("Class loader of a regular object must be its class's loader",
                Dummy.class.getClassLoader(), dummyLoader);
    }

    @Test(expected = NullPointerException.class)
    public void testGetClassLoaderOfObject_nullArgumentThrows() {
        // 2. Null argument – the current implementation throws NPE, so we assert that
        Loader.getClassLoaderOfObject(null);
    }

    @Test
    public void testGetClassLoaderOfObject_classLoaderInstance() {
        // 3. Passing a ClassLoader instance – should return the same instance
        ClassLoader current = Thread.currentThread().getContextClassLoader();
        ClassLoader loaderFromLoader = Loader.getClassLoaderOfObject(current);
        assertSame("When a ClassLoader is passed, the same instance must be returned",
                current, loaderFromLoader);
    }
}
