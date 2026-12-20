package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.URL;

/**
 * Tests for {@link Loader#getResourceBySelfClassLoader(String)}.
 *
 * The test verifies that a known class‑file resource can be located using the
 * method's self‑classloader and that a non‑existent resource yields {@code null}.
 */
public class Loader_getResourceBySelfClassLoader_4_STest {

    @Test
    public void testGetResourceBySelfClassLoader() {
        // Positive case: load the Loader class file itself.
        String existingResource = "ch/qos/logback/core/util/Loader.class";
        URL url = Loader.getResourceBySelfClassLoader(existingResource);
        assertNotNull("URL should not be null for an existing resource", url);
        // The URL should end with the resource path (allowing for possible leading '/' on some classloaders).
        assertThat(url.getPath(), Matchers.endsWith(existingResource));

        // Negative case: request a resource that does not exist.
        String missingResource = "nonexistent/resource/does/not/exist.txt";
        URL missingUrl = Loader.getResourceBySelfClassLoader(missingResource);
        assertNull("URL should be null for a missing resource", missingUrl);
    }
}
