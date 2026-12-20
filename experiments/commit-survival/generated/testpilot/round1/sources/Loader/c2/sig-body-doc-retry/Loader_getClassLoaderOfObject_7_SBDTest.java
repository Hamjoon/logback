package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_SBDTest {

    @Test
    public void testGetClassLoaderOfObject() {
        // Normal case: non‑null object should return its class loader.
        // Use an instance of a class that is loaded by the application class loader
        // (this test class itself) to avoid the bootstrap class loader (which is null).
        Loader_getClassLoaderOfObject_7_SBDTest sample = new Loader_getClassLoaderOfObject_7_SBDTest();
        ClassLoader cl = Loader.getClassLoaderOfObject(sample);
        assertNotNull("Class loader must not be null", cl);
        assertSame(
                "Returned class loader must be the object's class loader",
                sample.getClass().getClassLoader(),
                cl
        );

        // Edge case: null argument must throw NullPointerException
        try {
            Loader.getClassLoaderOfObject(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
