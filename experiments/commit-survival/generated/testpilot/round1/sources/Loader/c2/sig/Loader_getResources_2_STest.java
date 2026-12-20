package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.net.URL;
import java.io.IOException;

/**
 * Tests for {@link Loader#getResources(String, ClassLoader)}.
 */
public class Loader_getResources_2_STest {

    @Test
    public void testGetResources() throws IOException {
        // The resource we know exists in the same JAR / class‑path as this test.
        String resource = "ch/qos/logback/core/util/Loader.class";

        // Use the class loader that loaded Loader itself.
        ClassLoader classLoader = Loader.class.getClassLoader();

        // Invoke the method under test.
        Set<URL> urls = Loader.getResources(resource, classLoader);

        // Basic sanity checks.
        assertNotNull("Resulting set must not be null", urls);
        assertFalse("Resulting set must contain at least one URL", urls.isEmpty());

        // Verify that at least one of the returned URLs actually points to the requested resource.
        boolean found = urls.stream()
                .anyMatch(url -> {
                    String path = url.getPath();
                    // URL.getPath may be URL‑encoded; we simply check that it ends with the resource name.
                    return path.endsWith(resource);
                });

        assertTrue("The set of URLs should contain the requested resource: " + resource, found);
    }
}
