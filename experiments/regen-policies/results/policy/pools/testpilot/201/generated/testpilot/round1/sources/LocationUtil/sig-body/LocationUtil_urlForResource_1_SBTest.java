package ch.qos.logback.core.util;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;

public class LocationUtil_urlForResource_1_SBTest {

    @Test
    public void testUrlForResource() throws IOException {
        // 1. null argument -> NullPointerException
        try {
            LocationUtil.urlForResource(null);
            fail("Expected NullPointerException for null location");
        } catch (NullPointerException e) {
            // expected
        }

        // 2. plain classpath resource (no scheme)
        String classpathResource = "ch/qos/logback/core/util/LocationUtil_urlForResource_1_SBTest.class";
        URL url1 = LocationUtil.urlForResource(classpathResource);
        assertNotNull("URL should not be null for existing classpath resource", url1);
        assertTrue("URL should point to a .class file", url1.getPath().endsWith(classpathResource));

        // 3. classpath scheme with leading slash
        String classpathSchemeResource = "classpath:/ch/qos/logback/core/util/LocationUtil_urlForResource_1_SBTest.class";
        URL url2 = LocationUtil.urlForResource(classpathSchemeResource);
        assertNotNull("URL should not be null for classpath: scheme", url2);
        assertTrue("URL should point to a .class file", url2.getPath().endsWith(classpathResource));

        // 4. classpath scheme with empty path -> MalformedURLException
        try {
            LocationUtil.urlForResource("classpath:");
            fail("Expected MalformedURLException for empty classpath scheme");
        } catch (MalformedURLException e) {
            // expected
        }

        // 5. file scheme – create a temporary file and resolve it
        File tempFile = File.createTempFile("locutil-test", ".txt");
        tempFile.deleteOnExit();
        String fileLocation = "file:" + tempFile.getAbsolutePath();
        URL url3 = LocationUtil.urlForResource(fileLocation);
        assertNotNull("URL should not be null for file scheme", url3);
        assertEquals("URL should point to the temporary file", tempFile.getAbsolutePath(), url3.getPath());

        // 6. non‑existent resource -> FileNotFoundException
        try {
            LocationUtil.urlForResource("nonexistent.resource");
            fail("Expected FileNotFoundException for missing resource");
        } catch (FileNotFoundException e) {
            // expected
        }
    }
}
