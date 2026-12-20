package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Loader#loadClass(String, Context)}.
 */
public class Loader_loadClass_6_SBTest {

    /**
     * Verifies that {@code Loader.loadClass} uses the thread context
     * {@link ClassLoader} when the supplied {@link Context} is {@code null}
     * and that it forwards the class name correctly.
     */
    @Test
    public void testLoadClass() throws Exception {
        // --- arrange ---------------------------------------------------------
        // a custom ClassLoader that records the name it is asked to load
        class RecordingClassLoader extends ClassLoader {
            private String requestedName;

            RecordingClassLoader(ClassLoader parent) {
                super(parent);
            }

            @Override
            public Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                // record the first request (the test class we are interested in)
                if (requestedName == null) {
                    requestedName = name;
                }
                return super.loadClass(name, resolve);
            }

            String getRequestedName() {
                return requestedName;
            }
        }

        // preserve the original context class loader so we can restore it later
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        RecordingClassLoader recordingLoader = new RecordingClassLoader(original);
        Thread.currentThread().setContextClassLoader(recordingLoader);

        try {
            // --- act -----------------------------------------------------------
            // ask Loader to load a well‑known class; we pass null for Context
            // so that Loader falls back to the thread‑context ClassLoader.
            Class<?> loaded = Loader.loadClass("java.lang.String", null);

            // --- assert --------------------------------------------------------
            // the returned class must be the expected one
            assertEquals("Returned class should be java.lang.String", String.class, loaded);
            // the custom loader must have been invoked with the exact name
            assertEquals("Class name passed to ClassLoader is incorrect",
                    "java.lang.String", recordingLoader.getRequestedName());
        } finally {
            // --- cleanup -------------------------------------------------------
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
