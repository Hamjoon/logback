package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_SBDTest {

    // Simple inner class to have a non‑bootstrap class loader
    private static class Dummy {}

    @Test
    public void testGetClassLoaderOfObject() {
        // 1. Normal object – should return the class loader of its class
        Dummy dummy = new Dummy();
        ClassLoader expected = Dummy.class.getClassLoader();
        ClassLoader actual = Loader.getClassLoaderOfObject(dummy);
        assertSame("Class loader returned should match the object's class loader", expected, actual);

        // 2. Null argument – should throw NullPointerException with the expected message
        try {
            Loader.getClassLoaderOfObject(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException npe) {
            assertEquals("Argument cannot be null", npe.getMessage());
        }
    }
}
