package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_SBTest {

    /** Simple user‑defined class that will be loaded by the application class loader. */
    private static class Dummy {
        // no content needed
    }

    @Test
    public void testGetClassLoaderOfObject() {
        // Verify that a non‑null object returns its class's class loader.
        // Use a user‑defined class (Dummy) because core JDK classes like String are
        // loaded by the bootstrap class loader, whose getClassLoader() returns null.
        Dummy sample = new Dummy();
        ClassLoader expected = sample.getClass().getClassLoader();
        ClassLoader actual = Loader.getClassLoaderOfObject(sample);
        assertSame("Returned ClassLoader should be the object's class loader",
                expected, actual);

        // Verify that a null argument throws NullPointerException.
        try {
            Loader.getClassLoaderOfObject(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException e) {
            // Expected exception
        }
    }
}
