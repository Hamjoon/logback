package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.URL;

/**
 * Tests for {@link Loader#getResource(String, ClassLoader)}.
 */
public class Loader_getResource_3_SDTest {

    @Test
    public void testGetResource() {
        // Build the resource name for this test class (its .class file)
        String resource = Loader_getResource_3_SDTest.class.getName()
                .replace('.', '/') + ".class";

        // 1) Use an explicit, non‑null ClassLoader
        ClassLoader explicitCl = Loader_getResource_3_SDTest.class.getClassLoader();
        URL urlFromExplicit = Loader.getResource(resource, explicitCl);
        assertNotNull("URL should be found with explicit class loader", urlFromExplicit);
        assertThat(urlFromExplicit.getPath(), Matchers.endsWith(resource));

        // 2) Use a null ClassLoader – the method should fall back to the thread context loader.
        // Ensure the thread context class loader is set to the explicit one for the test.
        ClassLoader originalContextCl = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(explicitCl);
            URL urlFromNull = Loader.getResource(resource, null);
            assertNotNull("URL should be found with null class loader (fallback to context)", urlFromNull);
            // The two URLs should point to the same location
            assertEquals("Both lookups should resolve to the same URL", urlFromExplicit, urlFromNull);
        } finally {
            // Restore the original context class loader to avoid side‑effects on other tests
            Thread.currentThread().setContextClassLoader(originalContextCl);
        }
    }
}
