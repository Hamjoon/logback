package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.net.URL;
import java.util.Set;

/**
 * Tests for {@link Loader#getResources(String, ClassLoader)}.
 */
public class Loader_getResources_2_STest {

    @Test
    public void testGetResources() throws IOException {
        // Use a well‑known class that is guaranteed to be on the runtime classpath.
        String resourceName = "java/lang/String.class";

        // Use the current thread's context class loader (the typical loader used by Loader#getResources).
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // Invoke the method under test.
        Set<URL> urls = Loader.getResources(resourceName, cl);

        // Basic sanity checks.
        assertNotNull("Resulting set must not be null", urls);
        assertFalse("Resulting set must contain at least one URL", urls.isEmpty());

        // Verify that at least one of the returned URLs points to the expected resource.
        boolean found = urls.stream()
                .anyMatch(url -> url.getPath().endsWith("/java/lang/String.class"));
        assertTrue("The set should contain a URL ending with java/lang/String.class", found);
    }
}
