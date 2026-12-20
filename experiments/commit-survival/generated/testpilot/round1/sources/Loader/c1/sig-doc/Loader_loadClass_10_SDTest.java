package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Loader_loadClass_10_SDTest {

    @Test
    public void testLoadClass() throws Exception {
        // Positive case: a known class should be loaded successfully.
        Class<?> loaded = Loader.loadClass("java.lang.String");
        assertEquals("Loaded class should be java.lang.String", String.class, loaded);

        // Negative case: loading a non‑existent class must throw ClassNotFoundException.
        try {
            Loader.loadClass("non.existent.ClassXYZ");
            fail("Expected ClassNotFoundException for a non‑existent class");
        } catch (ClassNotFoundException e) {
            // Verify that the exception message contains the requested class name.
            assertThat(e.getMessage(), Matchers.containsString("non.existent.ClassXYZ"));
        }
    }
}
