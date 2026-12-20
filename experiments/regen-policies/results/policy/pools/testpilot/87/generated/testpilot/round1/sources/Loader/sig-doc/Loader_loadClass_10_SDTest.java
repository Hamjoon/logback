package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_loadClass_10_SDTest {

    @Test
    public void testLoadClass() throws Exception {
        // Positive test: load a known class
        Class<?> stringClass = Loader.loadClass("java.lang.String");
        assertNotNull("Loaded class should not be null", stringClass);
        assertEquals("java.lang.String", stringClass.getName());

        // Negative test: attempt to load a non‑existent class and expect ClassNotFoundException
        try {
            Loader.loadClass("non.existent.ClassXYZ");
            fail("Expected ClassNotFoundException for a non‑existent class");
        } catch (ClassNotFoundException e) {
            // Expected exception – test passes
        }
    }
}
