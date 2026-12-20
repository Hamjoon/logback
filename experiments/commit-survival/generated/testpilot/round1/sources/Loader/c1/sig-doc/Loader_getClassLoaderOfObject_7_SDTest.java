package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_SDTest {

    // Simple helper class to obtain a non‑bootstrap class loader
    private static class Dummy {}

    @Test
    public void testGetClassLoaderOfObject() {
        // 1. null argument → should return the system class loader
        ClassLoader systemCl = ClassLoader.getSystemClassLoader();
        assertSame("Null argument should yield system class loader",
                systemCl,
                Loader.getClassLoaderOfObject(null));

        // 2. Passing a Class object → should return its defining class loader
        ClassLoader dummyCl = Dummy.class.getClassLoader();
        assertSame("Class argument should yield its class loader",
                dummyCl,
                Loader.getClassLoaderOfObject(Dummy.class));

        // 3. Passing an instance of a class → should return the instance's class loader
        Dummy dummyInstance = new Dummy();
        assertSame("Object instance should yield its class loader",
                dummyCl,
                Loader.getClassLoaderOfObject(dummyInstance));

        // 4. Passing a ClassLoader directly → should return the same loader
        ClassLoader contextCl = Thread.currentThread().getContextClassLoader();
        assertSame("ClassLoader argument should be returned unchanged",
                contextCl,
                Loader.getClassLoaderOfObject(contextCl));
    }
}
