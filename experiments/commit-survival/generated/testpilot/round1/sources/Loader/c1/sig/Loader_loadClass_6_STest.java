package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Loader_loadClass_6_STest {

    @Test
    public void testLoadClass() throws Exception {
        // -----------------------------------------------------------------
        // 1. Successful load of a known class (java.lang.String)
        // -----------------------------------------------------------------
        Class<?> loaded = Loader.loadClass("java.lang.String", null);
        assertEquals("Loaded class should be java.lang.String", String.class, loaded);

        // -----------------------------------------------------------------
        // 2. Attempt to load a non‑existent class – should throw CNFE
        // -----------------------------------------------------------------
        try {
            Loader.loadClass("non.existent.FooBarBaz", null);
            fail("Expected ClassNotFoundException for a non‑existent class");
        } catch (ClassNotFoundException e) {
            // Verify that the exception message contains the requested class name
            assertThat(e.getMessage(), Matchers.containsString("non.existent.FooBarBaz"));
        }

        // -----------------------------------------------------------------
        // 3. Load using a mocked Context that supplies a custom ClassLoader
        // -----------------------------------------------------------------
        // Create a simple custom class loader that can load java.util.ArrayList
        ClassLoader customLoader = new ClassLoader(this.getClass().getClassLoader()) {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if ("java.util.ArrayList".equals(name)) {
                    return super.loadClass(name);
                }
                throw new ClassNotFoundException(name);
            }
        };

        // Mock Context to return the custom loader
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getClassLoader()).thenReturn(customLoader);

        Class<?> arrayListClass = Loader.loadClass("java.util.ArrayList", mockContext);
        assertEquals("Loaded class should be java.util.ArrayList via custom Context",
                     java.util.ArrayList.class, arrayListClass);
    }
}
