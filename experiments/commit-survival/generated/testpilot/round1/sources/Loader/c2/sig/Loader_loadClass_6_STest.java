package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Loader#loadClass(String, Context)}.
 */
public class Loader_loadClass_6_STest {

    // a simple class used for loading
    public static class Dummy {}

    /**
     * A ClassLoader that records the name of the class it was asked to load.
     */
    public static class RecordingClassLoader extends ClassLoader {
        private String lastRequestedName;

        public RecordingClassLoader(ClassLoader parent) {
            super(parent);
        }

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            // Record the request before delegating to the parent loader
            this.lastRequestedName = name;
            return super.loadClass(name);
        }

        public String getLastRequestedName() {
            return lastRequestedName;
        }
    }

    @Test
    public void testLoadClass() throws Exception {
        // ------------------------------------------------------------
        // 1. Verify that the Context‑provided ClassLoader is used.
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        RecordingClassLoader recordingLoader = new RecordingClassLoader(Loader.class.getClassLoader());
        Mockito.when(mockContext.getClassLoader()).thenReturn(recordingLoader);

        Class<?> loaded = Loader.loadClass(Dummy.class.getName(), mockContext);
        assertEquals("Loader should return the Dummy class", Dummy.class, loaded);
        assertEquals("Context's ClassLoader must have been used",
                Dummy.class.getName(),
                recordingLoader.getLastRequestedName());

        // ------------------------------------------------------------
        // 2. Verify fallback to Loader's own ClassLoader when context is null.
        // ------------------------------------------------------------
        Class<?> loadedNoContext = Loader.loadClass(Dummy.class.getName(), null);
        assertEquals("Loader should still load Dummy when context is null", Dummy.class, loadedNoContext);

        // ------------------------------------------------------------
        // 3. Verify that a null class name results in IllegalArgumentException.
        // ------------------------------------------------------------
        try {
            Loader.loadClass(null, mockContext);
            fail("Expected IllegalArgumentException for null class name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("cannot be null"));
        }
    }
}
