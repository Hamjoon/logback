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
public class Loader_getResourceBySelfClassLoader_4_SDTest {

    @Test
    public void testGetResourceBySelfClassLoader() {
        // -------------------------------------------------
        // 1. Existing resource – the Loader class file itself.
        // -------------------------------------------------
        String existingResource = "ch/qos/logback/core/util/Loader.class";
        URL existingUrl = Loader.getResourceBySelfClassLoader(existingResource);
        assertNotNull("URL should not be null for an existing resource", existingUrl);
        // The URL should end with the resource path we asked for.
        assertThat("URL should point to the requested resource",
                existingUrl.toString(), Matchers.endsWith(existingResource));

        // -------------------------------------------------
        // 2. Non‑existent resource – should return null.
        // -------------------------------------------------
        String missingResource = "nonexistent/resource/doesnotexist.txt";
        URL missingUrl = Loader.getResourceBySelfClassLoader(missingResource);
        assertNull("URL should be null for a missing resource", missingUrl);
    }
}
