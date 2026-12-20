package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;

/**
 * Tests for {@link Loader#loadClass(String)}.
 */
public class Loader_loadClass_10_SDTest {

    /**
     * Verifies that {@code Loader.loadClass} first attempts to load the class
     * via the thread context class loader and falls back to {@code Class.forName}
     * when the context loader cannot find the class. Also checks that a
     * {@code ClassNotFoundException} is propagated for unknown classes.
     */
    @Test
    public void testLoadClass() throws Exception {
        // Preserve the original context class loader so we can restore it later.
        ClassLoader originalContextClassLoader = Thread.currentThread().getContextClassLoader();

        // A simple ClassLoader that records whether its loadClass method was invoked.
        class RecordingClassLoader extends ClassLoader {
            private boolean loadClassInvoked = false;

            RecordingClassLoader(ClassLoader parent) {
                super(parent);
            }

            @Override
            public Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                loadClassInvoked = true;
                // Delegate to the parent (the usual delegation model).
                return super.loadClass(name, resolve);
            }

            boolean wasLoadClassInvoked() {
                return loadClassInvoked;
            }
        }

        RecordingClassLoader recordingLoader = new RecordingClassLoader(originalContextClassLoader);
        try {
            // Install the recording loader as the thread context loader.
            Thread.currentThread().setContextClassLoader(recordingLoader);

            // -----------------------------------------------------------------
            // 1. Successful load – the class should be found via the context loader.
            // -----------------------------------------------------------------
            Class<?> loaded = Loader.loadClass("java.util.ArrayList");
            assertEquals("Loaded class should be java.util.ArrayList", ArrayList.class, loaded);
            assertTrue("Context class loader should have been consulted",
                    recordingLoader.wasLoadClassInvoked());

            // Reset the flag for the next part of the test.
            // (Create a fresh loader to avoid interference.)
            recordingLoader = new RecordingClassLoader(originalContextClassLoader);
            Thread.currentThread().setContextClassLoader(recordingLoader);

            // -----------------------------------------------------------------
            // 2. Fallback behavior – use a context loader that cannot find the class.
            // -----------------------------------------------------------------
            // Create a ClassLoader that deliberately throws ClassNotFoundException
            // for any class other than java.lang.Object (which the parent can still load).
            ClassLoader failingLoader = new ClassLoader(originalContextClassLoader) {
                @Override
                public Class<?> loadClass(String name) throws ClassNotFoundException {
                    if ("java.lang.Object".equals(name)) {
                        return super.loadClass(name);
                    }
                    throw new ClassNotFoundException(name);
                }
            };
            Thread.currentThread().setContextClassLoader(failingLoader);

            // Loader should fall back to Class.forName and still succeed.
            Class<?> fallbackLoaded = Loader.loadClass("java.lang.String");
            assertEquals("Fallback load should return java.lang.String", String.class, fallbackLoaded);

            // -----------------------------------------------------------------
            // 3. Class not found – ensure the exception is propagated.
            // -----------------------------------------------------------------
            try {
                Loader.loadClass("non.existent.ClassXYZ");
                fail("Expected ClassNotFoundException for a non‑existent class");
            } catch (ClassNotFoundException e) {
                // Expected path – optionally verify the message contains the class name.
                assertTrue("Exception message should contain the missing class name",
                        e.getMessage().contains("non.existent.ClassXYZ"));
            }
        } finally {
            // Restore the original context class loader to avoid side effects on other tests.
            Thread.currentThread().setContextClassLoader(originalContextClassLoader);
        }
    }
}
