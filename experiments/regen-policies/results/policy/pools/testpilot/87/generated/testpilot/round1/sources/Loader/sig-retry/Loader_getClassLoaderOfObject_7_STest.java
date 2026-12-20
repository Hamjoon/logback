package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_STest {

    // a simple helper class to obtain a distinct ClassLoader reference
    private static class Dummy {}

    @Test
    public void testGetClassLoaderOfObject_NonNull() {
        // 1. Non‑null object: should return the ClassLoader that loaded the object's class
        Dummy dummyInstance = new Dummy();
        ClassLoader expected = Dummy.class.getClassLoader();
        ClassLoader actual = Loader.getClassLoaderOfObject(dummyInstance);
        assertSame("ClassLoader for non‑null object should be its class's loader", expected, actual);
    }

    @Test
    public void testGetClassLoaderOfObject_Null() {
        // 2. Null object: the current implementation throws NullPointerException,
        //    so we verify that behaviour.
        try {
            Loader.getClassLoaderOfObject(null);
            fail("Expected NullPointerException when passing null to getClassLoaderOfObject");
        } catch (NullPointerException e) {
            // expected path
        }
    }
}
