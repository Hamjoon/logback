package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class Loader_loadClass_6_STest {

    @Test
    public void testLoadClass() throws Exception {
        // -----------------------------------------------------------------
        // A ClassLoader that records the name of the class it is asked to load
        // -----------------------------------------------------------------
        class RecordingClassLoader extends ClassLoader {
            String lastRequested;

            RecordingClassLoader(ClassLoader parent) {
                super(parent);
            }

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                // Record the request before delegating to the parent implementation
                lastRequested = name;
                return super.loadClass(name);
            }
        }

        // --------------------------------------------------------------
        // Prepare a mock Context that returns our RecordingClassLoader
        // --------------------------------------------------------------
        RecordingClassLoader recordingCl = new RecordingClassLoader(Loader.class.getClassLoader());
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getClassLoader()).thenReturn(recordingCl);

        // --------------------------------------------------------------
        // 1) When a Context is supplied, Loader should use its ClassLoader
        // --------------------------------------------------------------
        Class<?> stringCls = Loader.loadClass("java.lang.String", mockContext);
        assertEquals("Returned class should be java.lang.String", String.class, stringCls);
        assertEquals("Loader must have asked the Context's ClassLoader for the class",
                "java.lang.String", recordingCl.lastRequested);

        // --------------------------------------------------------------
        // 2) When the Context is null, Loader falls back to its own loader
        // --------------------------------------------------------------
        Class<?> integerCls = Loader.loadClass("java.lang.Integer", null);
        assertEquals("Returned class should be java.lang.Integer", Integer.class, integerCls);
        // The class loader used for the null‑context case should NOT be our recording loader
        assertNotSame("When context is null, Loader should not use the custom loader",
                recordingCl, integerCls.getClassLoader());
    }
}
