package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_loadClass_10_STest {

    @Test
    public void testLoadClass() throws Exception {
        // Verify that a known class can be loaded.
        Class<?> stringClass = Loader.loadClass("java.lang.String");
        assertEquals(String.class, stringClass);

        // Verify that attempting to load a non‑existent class results in ClassNotFoundException.
        try {
            Loader.loadClass("non.existent.FooBar");
            fail("Expected ClassNotFoundException to be thrown for an unknown class name");
        } catch (ClassNotFoundException e) {
            // Expected exception – test passes.
        }
    }
}
