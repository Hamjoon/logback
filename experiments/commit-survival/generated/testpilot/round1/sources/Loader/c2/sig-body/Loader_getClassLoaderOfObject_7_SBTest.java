package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_SBTest {

    @Test
    public void testGetClassLoaderOfObject() {
        // Verify that a non‑null object returns its class's class loader
        String sample = "test";
        ClassLoader loader = Loader.getClassLoaderOfObject(sample);
        assertSame("Returned ClassLoader should be the object's class loader",
                sample.getClass().getClassLoader(), loader);

        // Verify that a null argument throws NullPointerException
        try {
            Loader.getClassLoaderOfObject(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException e) {
            // Expected exception
        }
    }
}
