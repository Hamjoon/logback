package ch.qos.logback.core.util;

import ch.qos.logback.classic.LoggerContext;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Loader#loadClass(String, Context)}.
 */
public class Loader_loadClass_6_STest {

    /**
     * Verifies that {@code Loader.loadClass} uses the {@link LoggerContext#getClassLoader()}
     * when a non‑null context is supplied and falls back to the thread‑context
     * {@link ClassLoader} when the context is {@code null}.
     */
    @Test
    public void testLoadClass() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify usage of the Context's ClassLoader
        // --------------------------------------------------------------------
        TestClassLoader contextLoader = new TestClassLoader();

        // LoggerContext implements the Context interface and provides a
        // getClassLoader()/setClassLoader() pair.
        LoggerContext loggerContext = new LoggerContext();
        loggerContext.setClassLoader(contextLoader);

        Class<?> clazzFromContext = Loader.loadClass("java.lang.String", loggerContext);
        assertEquals("Should load java.lang.String", String.class, clazzFromContext);
        assertEquals("Loader must delegate to the Context's ClassLoader",
                "java.lang.String", contextLoader.getLastLoaded());

        // --------------------------------------------------------------------
        // 2. Verify fallback to the thread‑context ClassLoader when Context is null
        // --------------------------------------------------------------------
        // Save the original thread‑context loader so we can restore it later.
        ClassLoader originalTCCL = Thread.currentThread().getContextClassLoader();

        try {
            TestClassLoader threadLoader = new TestClassLoader();
            Thread.currentThread().setContextClassLoader(threadLoader);

            Class<?> clazzFromThread = Loader.loadClass("java.lang.Integer", null);
            assertEquals("Should load java.lang.Integer", Integer.class, clazzFromThread);
            assertEquals("Loader must fall back to the thread‑context ClassLoader",
                    "java.lang.Integer", threadLoader.getLastLoaded());
        } finally {
            // Restore the original thread‑context ClassLoader to avoid side effects.
            Thread.currentThread().setContextClassLoader(originalTCCL);
        }
    }

    /**
     * Simple {@link ClassLoader} that records the name of the last class it was asked
     * to load and then delegates to its parent.
     */
    private static class TestClassLoader extends ClassLoader {
        private String lastLoaded;

        TestClassLoader() {
            super(TestClassLoader.class.getClassLoader());
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            // Record the request before delegating.
            lastLoaded = name;
            return super.loadClass(name, resolve);
        }

        String getLastLoaded() {
            return lastLoaded;
        }
    }
}
