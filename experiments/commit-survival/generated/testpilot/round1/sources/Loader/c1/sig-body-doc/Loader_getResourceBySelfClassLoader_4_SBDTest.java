package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.net.URL;

/**
 * Tests for {@link Loader#getResourceBySelfClassLoader(String)}.
 */
public class Loader_getResourceBySelfClassLoader_4_SBDTest {

    @Test
    public void testGetResourceBySelfClassLoader() {
        // Positive case: request a resource that is known to exist – the Loader class file itself.
        String existingResource = "ch/qos/logback/core/util/Loader.class";
        URL url = Loader.getResourceBySelfClassLoader(existingResource);
        assertNotNull("URL should not be null for an existing resource", url);
        // The URL should end with the resource path we asked for.
        assertThat(url.toString(), endsWith(existingResource));

        // Negative case: request a resource that does not exist.
        String missingResource = "nonexistent/resource/does/not/exist.txt";
        URL missingUrl = Loader.getResourceBySelfClassLoader(missingResource);
        assertNull("URL should be null for a missing resource", missingUrl);
    }
}
