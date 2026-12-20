package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.net.URL;
import java.util.Set;

/**
 * Tests for {@link Loader#getResources(String, ClassLoader)}.
 */
public class Loader_getResources_2_STest {

    @Test
    public void testGetResources() throws IOException {
        ClassLoader cl = Loader_getResources_2_STest.class.getClassLoader();

        // 1. Existing resource – the JDK's String class file.
        String existingResource = "java/lang/String.class";
        Set<URL> existingUrls = Loader.getResources(existingResource, cl);
        assertNotNull("Result set should not be null for existing resource", existingUrls);
        assertFalse("Result set should contain at least one URL for existing resource", existingUrls.isEmpty());
        // Every URL should be non‑null and end with the requested resource name.
        for (URL url : existingUrls) {
            assertNotNull("URL in result set must not be null", url);
            assertThat("URL should point to the requested resource",
                    url.toString(), Matchers.endsWith(existingResource));
        }

        // 2. Non‑existent resource – should yield an empty set, not null.
        String missingResource = "nonexistent.resource.abc";
        Set<URL> missingUrls = Loader.getResources(missingResource, cl);
        assertNotNull("Result set should not be null for missing resource", missingUrls);
        assertTrue("Result set should be empty for missing resource", missingUrls.isEmpty());
    }
}
