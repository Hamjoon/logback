package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_SBDTest {

    @Test
    public void testGetClassLoaderOfObject() {
        // Verify that a non‑null object returns the class loader of its class.
        // Use a class that is loaded by the application class loader (not the bootstrap loader).
        Loader sample = new Loader();
        ClassLoader expected = Loader.class.getClassLoader();
        ClassLoader actual = Loader.getClassLoaderOfObject(sample);
        assertSame("Class loader should match the object's class loader", expected, actual);

        // Verify that passing null throws NullPointerException.
        try {
            Loader.getClassLoaderOfObject(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException e) {
            // expected exception
        }
    }
}
