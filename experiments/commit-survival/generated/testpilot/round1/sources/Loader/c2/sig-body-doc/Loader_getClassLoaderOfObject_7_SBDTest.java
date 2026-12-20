package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_SBDTest {

    @Test
    public void testGetClassLoaderOfObject() {
        // Normal case: non‑null object should return its class loader
        String sample = "sample";
        ClassLoader cl = Loader.getClassLoaderOfObject(sample);
        assertNotNull("Class loader must not be null", cl);
        assertSame("Returned class loader must be the object's class loader",
                sample.getClass().getClassLoader(), cl);

        // Edge case: null argument must throw NullPointerException
        try {
            Loader.getClassLoaderOfObject(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
