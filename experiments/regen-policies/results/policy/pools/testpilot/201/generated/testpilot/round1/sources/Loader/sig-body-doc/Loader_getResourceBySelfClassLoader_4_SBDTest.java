package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.URL;

/**
 * Tests for {@link Loader#getResourceBySelfClassLoader(String)}.
 */
public class Loader_getResourceBySelfClassLoader_4_SBDTest {

    @Test
    public void testGetResourceBySelfClassLoader() {
        // --------------------------------------------------------------------
        // Positive case: the Loader class file itself should be found via the
        // class loader that loaded Loader.class.
        // --------------------------------------------------------------------
        String existingResource = "ch/qos/logback/core/util/Loader.class";
        URL existingUrl = Loader.getResourceBySelfClassLoader(existingResource);
        assertNotNull("Expected a non‑null URL for an existing resource", existingUrl);
        // The URL should end with the resource path we asked for.
        assertThat("URL should point to the requested resource",
                existingUrl.toString(), Matchers.endsWith(existingResource));

        // --------------------------------------------------------------------
        // Negative case: a completely unknown resource must return null.
        // --------------------------------------------------------------------
        String missingResource = "nonexistent/resource/XYZ.txt";
        URL missingUrl = Loader.getResourceBySelfClassLoader(missingResource);
        assertNull("Expected null for a resource that does not exist", missingUrl);
    }
}
