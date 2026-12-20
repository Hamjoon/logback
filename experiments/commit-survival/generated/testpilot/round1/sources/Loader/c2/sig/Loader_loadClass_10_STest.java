package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Loader_loadClass_10_STest {

    @Test
    public void testLoadClass() {
        // Positive case: load a known class
        try {
            Class<?> loaded = Loader.loadClass("java.lang.String");
            assertEquals("Loaded class should be java.lang.String", String.class, loaded);
        } catch (ClassNotFoundException e) {
            fail("Unexpected ClassNotFoundException for java.lang.String: " + e.getMessage());
        }

        // Negative case: attempt to load a non‑existent class and verify exception
        try {
            Loader.loadClass("non.existent.ClassXYZ");
            fail("Expected ClassNotFoundException for a non‑existent class");
        } catch (ClassNotFoundException e) {
            // Expected path – verify that the exception message mentions the class name
            assertThat(e.getMessage(), Matchers.containsString("non.existent.ClassXYZ"));
        }
    }
}
