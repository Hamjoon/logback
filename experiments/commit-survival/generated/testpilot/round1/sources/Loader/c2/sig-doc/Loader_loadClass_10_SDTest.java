package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Loader_loadClass_10_SDTest {

    @Test
    public void testLoadClass() {
        // Verify that a known class can be loaded.
        try {
            Class<?> loaded = Loader.loadClass("java.lang.String");
            assertEquals(String.class, loaded);
        } catch (ClassNotFoundException e) {
            fail("Unexpected ClassNotFoundException for java.lang.String: " + e.getMessage());
        }

        // Verify that attempting to load a non‑existent class results in ClassNotFoundException.
        try {
            Loader.loadClass("non.existent.ClassXYZ");
            fail("Expected ClassNotFoundException was not thrown for a missing class");
        } catch (ClassNotFoundException e) {
            // Expected path – ensure the exception message mentions the class name.
            assertThat(e.getMessage(), Matchers.containsString("non.existent.ClassXYZ"));
        }
    }
}
