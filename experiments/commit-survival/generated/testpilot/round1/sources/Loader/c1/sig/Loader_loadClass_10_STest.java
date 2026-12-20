package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Loader_loadClass_10_STest {

    @Test
    public void testLoadClass() {
        // Successful load of an existing class
        try {
            Class<?> loaded = Loader.loadClass("java.lang.String");
            assertEquals("Loaded class should be java.lang.String", String.class, loaded);
        } catch (ClassNotFoundException e) {
            fail("java.lang.String should be loadable, but ClassNotFoundException was thrown");
        }

        // Attempt to load a non‑existent class and verify that ClassNotFoundException is thrown
        try {
            Loader.loadClass("non.existent.ClassXYZ");
            fail("Expected ClassNotFoundException for a non‑existent class");
        } catch (ClassNotFoundException e) {
            // Expected path – verify that the exception message mentions the class name
            assertThat(e.getMessage(), Matchers.containsString("non.existent.ClassXYZ"));
        }
    }
}
