package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Loader#loadClass(String, Context)}.
 *
 * This test verifies that {@code Loader.loadClass} falls back to the
 * thread‑context {@link ClassLoader} when the supplied {@link Context}
 * does not provide a class loader (i.e. {@code context.getClassLoader()}
 * returns {@code null}). It also checks that the class name is forwarded
 * correctly to the class loader.
 */
public class Loader_loadClass_6_SBTest {

    /**
     * Verifies that {@code Loader.loadClass} uses the thread‑context
     * {@link ClassLoader} when the supplied {@link Context} does not
     * supply its own class loader and that the class name is passed
     * unchanged.
     */
    @Test
    public void testLoadClass() throws Exception {
        // -----------------------------------------------------------------
        // arrange: a custom ClassLoader that records the name it is asked to load
        class RecordingClassLoader extends ClassLoader {
            private String requestedName;

            RecordingClassLoader(ClassLoader parent) {
                super(parent);
            }

            @Override
            public Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                // Record the first request (the class we are interested in)
                if (requestedName == null) {
                    requestedName = name;
                }
                return super.loadClass(name, resolve);
            }

            String getRequestedName() {
                return requestedName;
            }
        }

        // Preserve the original context class loader so we can restore it later
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        RecordingClassLoader recordingLoader = new RecordingClassLoader(original);
        Thread.currentThread().setContextClassLoader(recordingLoader);

        // Create a mock Context that returns null for getClassLoader()
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getClassLoader()).thenReturn(null);

        try {
            // -----------------------------------------------------------------
            // act: ask Loader to load a well‑known class using the mock Context
            Class<?> loaded = Loader.loadClass("java.lang.String", mockContext);

            // -----------------------------------------------------------------
            // assert: the returned class must be the expected one
            assertEquals("Returned class should be java.lang.String", String.class, loaded);
            // and the custom loader must have been invoked with the exact name
            assertEquals("Class name passed to ClassLoader is incorrect",
                    "java.lang.String", recordingLoader.getRequestedName());
        } finally {
            // -----------------------------------------------------------------
            // cleanup: restore the original context class loader
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
