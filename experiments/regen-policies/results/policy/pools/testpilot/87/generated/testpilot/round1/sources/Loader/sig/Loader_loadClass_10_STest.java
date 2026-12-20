package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Loader_loadClass_10_STest {

    @Test
    public void testLoadClass() throws Exception {
        // ---- successful load -------------------------------------------------
        Class<?> stringClass = Loader.loadClass("java.lang.String");
        assertNotNull("Loaded class should not be null", stringClass);
        assertEquals("Loaded class should be java.lang.String", String.class, stringClass);
        // additional sanity check using Hamcrest
        assertThat(stringClass, is(String.class));
        assertTrue("String should be assignable to CharSequence", CharSequence.class.isAssignableFrom(stringClass));

        // ---- failure case -----------------------------------------------------
        try {
            Loader.loadClass("non.existent.FooBarBaz");
            fail("Expected ClassNotFoundException for a non‑existent class");
        } catch (ClassNotFoundException e) {
            // Verify that the exception message mentions the requested class name
            assertThat(e.getMessage(), containsString("non.existent.FooBarBaz"));
        }
    }
}
