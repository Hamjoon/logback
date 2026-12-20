package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_SBTest {

    // Simple class used to obtain a non‑bootstrap class loader
    private static class Dummy {}

    @Test
    public void testGetClassLoaderOfObject() {
        // ----- normal case -----
        Dummy dummyInstance = new Dummy();
        ClassLoader expected = Dummy.class.getClassLoader(); // may be null for bootstrap, but both sides are equal
        ClassLoader actual = Loader.getClassLoaderOfObject(dummyInstance);
        assertSame("ClassLoader returned should match the class's ClassLoader", expected, actual);

        // ----- null argument case -----
        try {
            Loader.getClassLoaderOfObject(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException e) {
            // expected exception
            assertEquals("Argument cannot be null", e.getMessage());
        }
    }
}
