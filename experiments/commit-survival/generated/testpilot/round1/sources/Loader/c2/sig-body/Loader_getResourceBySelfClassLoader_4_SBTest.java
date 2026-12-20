package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import java.net.URL;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Loader_getResourceBySelfClassLoader_4_SBTest {

    @Test
    public void testGetResourceBySelfClassLoader() {
        // Existing resource: the Loader class file itself
        String existingResource = "ch/qos/logback/core/util/Loader.class";
        URL existingUrl = Loader.getResourceBySelfClassLoader(existingResource);
        assertNotNull("URL should not be null for an existing resource", existingUrl);
        assertThat("URL should point to Loader.class", existingUrl.toString(),
                Matchers.endsWith("Loader.class"));

        // Non‑existent resource should yield null
        String missingResource = "nonexistent/resource/doesnotexist.txt";
        URL missingUrl = Loader.getResourceBySelfClassLoader(missingResource);
        assertNull("URL should be null for a missing resource", missingUrl);
    }
}
