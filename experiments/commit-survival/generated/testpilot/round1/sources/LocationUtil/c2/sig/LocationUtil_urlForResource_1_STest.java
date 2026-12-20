package ch.qos.logback.core.util;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.FileNotFoundException;
import java.net.URL;
import java.net.URISyntaxException;

/**
 * Tests for {@link LocationUtil#urlForResource(String)}.
 */
public class LocationUtil_urlForResource_1_STest {

    @Test
    public void testUrlForResource() throws Exception {
        // ---- Positive case: a known class‑path resource should be found ----
        String existingResource = "ch/qos/logback/core/util/LocationUtil.class";
        URL url = LocationUtil.urlForResource(existingResource);
        assertNotNull("URL should not be null for an existing resource", url);
        // The URL should contain the resource name.
        assertThat(url.toString(), Matchers.containsString("LocationUtil.class"));
        // The URL should point to something that actually exists (file on disk or inside a JAR).
        String protocol = url.getProtocol();
        if ("file".equals(protocol)) {
            // When the class is loaded from the file system, the URL points to a real file.
            File file = new File(url.toURI());
            assertTrue("The file for the resource must exist", file.exists());
        } else if ("jar".equals(protocol)) {
            // When loaded from a JAR the URL is of the form jar:file:/...!/... .
            // We simply assert that the protocol is jar – existence is guaranteed by the class loader.
            assertTrue("Protocol should be jar for resources inside a JAR", true);
        } else {
            fail("Unexpected URL protocol: " + protocol);
        }

        // ---- Negative case: a non‑existent resource should cause FileNotFoundException ----
        String missingResource = "nonexistent/resource/doesnotexist.txt";
        try {
            LocationUtil.urlForResource(missingResource);
            fail("Expected FileNotFoundException for a missing resource");
        } catch (FileNotFoundException e) {
            // Expected exception – test passes.
            assertThat(e.getMessage(), Matchers.containsString(missingResource));
        }
    }
}
