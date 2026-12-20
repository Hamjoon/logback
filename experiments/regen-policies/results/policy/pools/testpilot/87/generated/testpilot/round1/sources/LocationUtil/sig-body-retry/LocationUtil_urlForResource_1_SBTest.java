package ch.qos.logback.core.util;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;

public class LocationUtil_urlForResource_1_SBTest {

    @Test
    public void testUrlForResource() throws Exception {
        // 1. null argument should throw NullPointerException
        try {
            LocationUtil.urlForResource(null);
            fail("Expected NullPointerException for null location");
        } catch (NullPointerException e) {
            // expected
        }

        // 2. plain classpath resource (no scheme) should be found
        URL urlPlain = LocationUtil.urlForResource("java/lang/String.class");
        assertNotNull("URL for plain classpath resource must not be null", urlPlain);
        assertTrue("URL should end with the resource name",
                urlPlain.toString().endsWith("java/lang/String.class"));

        // 3. classpath scheme resource should be resolved the same way
        URL urlScheme = LocationUtil.urlForResource("classpath:java/lang/String.class");
        assertNotNull("URL for classpath: scheme must not be null", urlScheme);
        assertTrue("URL should end with the resource name",
                urlScheme.toString().endsWith("java/lang/String.class"));

        // 4. non‑existent resource should result in FileNotFoundException
        try {
            LocationUtil.urlForResource("nonexistent.resource");
            fail("Expected FileNotFoundException for missing resource");
        } catch (FileNotFoundException e) {
            // expected
        }

        // 5. malformed URL should result in MalformedURLException
        // Use a URL that is guaranteed to be malformed for the JDK URL parser.
        try {
            LocationUtil.urlForResource("http://:");
            fail("Expected MalformedURLException for malformed URL");
        } catch (MalformedURLException e) {
            // expected
        }
    }
}
