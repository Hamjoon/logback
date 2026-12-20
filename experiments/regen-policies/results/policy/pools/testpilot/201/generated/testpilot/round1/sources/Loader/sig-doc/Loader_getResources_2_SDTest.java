package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import java.io.IOException;
import java.net.URL;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Loader_getResources_2_SDTest {

    @Test
    public void testGetResources() throws IOException {
        // 1. Existing resource – the Loader class file itself.
        String existingResource = "ch/qos/logback/core/util/Loader.class";
        Set<URL> found = Loader.getResources(existingResource, Loader.class.getClassLoader());

        // The set must not be null or empty and must contain URLs that end with the requested resource name.
        assertNotNull("Resulting set should not be null", found);
        assertThat("At least one occurrence of the resource must be found", found, not(empty()));
        for (URL url : found) {
            assertTrue("Each URL should end with the resource name",
                    url.toString().endsWith(existingResource));
        }

        // 2. Non‑existent resource – should yield an empty set, not an exception.
        String missingResource = "this/does/not/exist/NoSuchFile.xyz";
        Set<URL> missing = Loader.getResources(missingResource, Loader.class.getClassLoader());
        assertNotNull("Resulting set for missing resource should not be null", missing);
        assertThat("Missing resource should produce an empty set", missing, empty());
    }
}
