package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_STest {

    // a simple helper class to obtain a distinct ClassLoader reference
    private static class Dummy {}

    @Test
    public void testGetClassLoaderOfObject() {
        // 1. Non‑null object: should return the ClassLoader that loaded the object's class
        Dummy dummyInstance = new Dummy();
        ClassLoader expectedForDummy = Dummy.class.getClassLoader();
        ClassLoader actualForDummy = Loader.getClassLoaderOfObject(dummyInstance);
        assertSame("ClassLoader for non‑null object should be its class's loader", expectedForDummy, actualForDummy);

        // 2. Null object: should fall back to the current thread's context ClassLoader
        ClassLoader expectedForNull = Thread.currentThread().getContextClassLoader();
        ClassLoader actualForNull = Loader.getClassLoaderOfObject(null);
        assertSame("ClassLoader for null object should be the thread context loader", expectedForNull, actualForNull);
    }
}
