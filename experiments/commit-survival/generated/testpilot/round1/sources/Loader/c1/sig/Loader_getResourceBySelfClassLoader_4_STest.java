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
public class Loader_getResourceBySelfClassLoader_4_STest {

    @Test
    public void testGetResourceBySelfClassLoader() {
        // ------------------------------------------------------------
        // 1. Verify that a known resource (the Loader class file itself)
        //    can be located via the self class loader.
        // ------------------------------------------------------------
        String existingResource = Loader.class.getName().replace('.', '/') + ".class";
        URL existingUrl = Loader.getResourceBySelfClassLoader(existingResource);
        assertNotNull("Expected a non‑null URL for an existing resource", existingUrl);
        // The URL should end with the resource path we asked for.
        assertThat("URL should point to the Loader class file",
                existingUrl.toString(), Matchers.endsWith(existingResource));

        // ------------------------------------------------------------
        // 2. Verify that a non‑existent resource yields null.
        // ------------------------------------------------------------
        String missingResource = "nonexistent_resource_12345.xyz";
        URL missingUrl = Loader.getResourceBySelfClassLoader(missingResource);
        assertNull("Expected null for a resource that does not exist", missingUrl);
    }
}
