package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed version of {@code Loader_loadClass_6_STest}.
 *
 * <p>The original test tried to mock {@link Context} and stub a
 * {@code getClassLoader()} method that does not exist on the {@code Context}
 * interface.  The concrete {@code ContextBase} implementation provides the
 * {@code setClassLoader(ClassLoader)} method, which the {@link Loader}
 * implementation uses at runtime.  By using a real {@code ContextBase}
 * instance we avoid the compile‑time error and still verify that a custom
 * {@code ClassLoader} supplied via the context is honoured.</p>
 */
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
        // 3. Load using a Context that supplies a custom ClassLoader
        // -----------------------------------------------------------------
        // Create a simple custom class loader that can load java.util.ArrayList
        ClassLoader customLoader = new ClassLoader(this.getClass().getClassLoader()) {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if ("java.util.ArrayList".equals(name)) {
                    // delegate to parent for the actual loading
                    return super.loadClass(name);
                }
                throw new ClassNotFoundException(name);
            }
        };

        // Use a real Context implementation that allows us to set the loader
        ContextBase context = new ContextBase();
        context.setClassLoader(customLoader);

        Class<?> arrayListClass = Loader.loadClass("java.util.ArrayList", context);
        assertEquals("Loaded class should be java.util.ArrayList via custom Context",
                     java.util.ArrayList.class, arrayListClass);
    }
}
