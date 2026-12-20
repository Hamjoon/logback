package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_SBTest {

    // Simple user‑defined class so that its class loader is not null (it will be the
    // application class loader). This avoids the bootstrap‑class‑loader case that
    // caused the original test to fail when using java.lang.String.
    private static class SampleClass {}

    @Test
    public void testGetClassLoaderOfObject() {
        // Verify that a non‑null object returns the class loader of its class
        SampleClass sample = new SampleClass();
        ClassLoader expected = sample.getClass().getClassLoader();
        ClassLoader actual = Loader.getClassLoaderOfObject(sample);
        assertSame("ClassLoader should match the object's class loader", expected, actual);

        // Verify that passing null throws NullPointerException
        try {
            Loader.getClassLoaderOfObject(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException e) {
            // Expected exception
        }
    }
}
